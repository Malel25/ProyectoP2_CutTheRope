package cuttherope.juego;

import cuttherope.hilos.HiloAudio;
import cuttherope.util.Pila;
import cuttherope.util.Textos;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JuegoCutTheRope extends JuegoBase {
    public static final double GRAVEDAD = 1200;
    public static final int PAUSA_REBOTE = 50;
    public static final double AMORTIGUACION = 0.04;
    public static final double PASO = 1.0 / 400;
    public static final double VELOCIDAD_BURBUJA = -110;
    public static final int VIDAS = 3;
    public static final int ANCHO = 720;
    public static final int ALTO = 560;

    private final Nivel nivel;
    private final HiloAudio audio;
    private final ColaMensajes mensajes;
    private final ColaEventos eventos = new ColaEventos();
    private final Pila<Corte> cortes = new Pila<Corte>();
    private OyenteJuego oyente;

    private Escenario escenario;
    private Burbuja burbujaActiva;
    private int vidas;
    private int fallos;
    private int puntajeParcial;
    private double tiempoRestante;
    private double tiempoUsado;
    private double reloj;
    private double acumulador;
    private boolean movimientoActivo;
    private boolean intentoActivo;
    private boolean tiempoAgotadoEmitido;
    private int pasosSinContacto = 1000;

    public JuegoCutTheRope(Nivel nivel, HiloAudio audio, ColaMensajes mensajes){
        this.nivel = nivel;
        this.audio = audio;
        this.mensajes = mensajes;
    }

    public void setOyente(OyenteJuego oyente){ this.oyente = oyente; }
    public Nivel getNivel(){ return nivel; }

    @Override
    public void iniciar(){
        synchronized(candado){
            vidas = VIDAS;
            fallos = 0;
            tiempoRestante = nivel.getTiempoLimite();
            tiempoUsado = 0;
            tiempoAgotadoEmitido = false;
            terminado = false;
            pausado = false;
            eventos.limpiar();
            reiniciarEscena();
        }
        mensajes.agregar(Textos.t("msg.nivel", nivel.getNumero()));
    }

    private void reiniciarEscena(){
        escenario = nivel.construir();
        cortes.vaciar();
        burbujaActiva = null;
        pasosSinContacto = 1000;
        reloj = 0;
        acumulador = 0;
        movimientoActivo = false;
        puntajeParcial = 0;
        intentoActivo = true;
        escenario.actualizarGeometria();
    }

    @Override
    public void actualizar(double segundos){
        synchronized(candado){
            if(pausado || terminado || !intentoActivo) return;
            acumulador += Math.min(segundos, 0.05);
            while(acumulador >= PASO - 1e-12 && intentoActivo){
                paso();
                acumulador -= PASO;
            }
            escenario.actualizarGeometria();
        }
    }

    private void paso(){
        Caramelo c = escenario.getCaramelo();
        if(movimientoActivo){
            reloj += PASO;
            for(Obstaculo o : escenario.obstaculos) o.actualizar(reloj);
        }
        if(c.enBurbuja){
            c.vy = VELOCIDAD_BURBUJA;
            c.vx *= Math.exp(-2 * PASO);
            c.x += c.vx * PASO;
            c.y += c.vy * PASO;
            for(Cuerda r : escenario.cuerdas) if(!r.isCortada()) restringir(c, r);
            if(burbujaActiva != null) burbujaActiva.seguir(c);
        }else{
            c.vy += GRAVEDAD * PASO;
            c.vx *= 1 - AMORTIGUACION * PASO;
            c.vy *= 1 - AMORTIGUACION * PASO;
            c.x += c.vx * PASO;
            c.y += c.vy * PASO;
            for(int pasada = 0; pasada < 3; pasada++){
                for(Cuerda r : escenario.cuerdas) if(!r.isCortada()) restringir(c, r);
            }
            for(Burbuja b : escenario.burbujas){
                if(b.intentarCapturar(c)){
                    c.enBurbuja = true;
                    burbujaActiva = b;
                    emitir(TipoEvento.BURBUJA_ENTRA, c);
                }
            }
        }
        if(pasosSinContacto < 1000) pasosSinContacto++;
        for(Obstaculo o : escenario.obstaculos){
            if(!o.choca(c)) continue;
            if(o.esLetal()){ emitirFatal(TipoEvento.PICO, c); return; }
            o.rebotar(c);
            if(pasosSinContacto > PAUSA_REBOTE) emitir(TipoEvento.REBOTE, c); pasosSinContacto = 0;
        }
        for(Estrella e : escenario.estrellas) if(e.intentarRecoger(c)) emitir(TipoEvento.ESTRELLA, c);
        if(escenario.getPersonaje().atrapa(c)){ emitirFatal(TipoEvento.META, c); return; }
        if(c.y > ALTO + 15 || c.x < -40 || c.x > ANCHO + 40 || c.y < -30) emitirFatal(TipoEvento.CAIDA, c);
    }

    private boolean colgando(Caramelo c){
        for(Cuerda r : escenario.cuerdas){
            if(r.isCortada()) continue;
            double d = Math.hypot(c.x - r.getAncla().getX(), c.y - r.getAncla().getY());
            if(d >= r.getLongitud() - 0.5) return true;
        }
        return false;
    }

    private void restringir(Caramelo c, Cuerda r){
        double ax = r.getAncla().getX(), ay = r.getAncla().getY();
        double dx = c.x - ax, dy = c.y - ay, d = Math.hypot(dx, dy);
        if(d > r.getLongitud()){
            double nx = dx / d, ny = dy / d;
            c.x = ax + nx * r.getLongitud();
            c.y = ay + ny * r.getLongitud();
            double vn = c.vx * nx + c.vy * ny;
            if(vn > 0){ c.vx -= vn * nx; c.vy -= vn * ny; }
        }
    }

    private void emitir(TipoEvento tipo, Caramelo c){ eventos.encolar(new EventoJuego(tipo, c.x, c.y)); }

    private void emitirFatal(TipoEvento tipo, Caramelo c){
        intentoActivo = false;
        emitir(tipo, c);
    }

    public void solicitarClic(double x, double y){
        if(isPausado() || isTerminado()) return;
        eventos.encolar(new EventoJuego(TipoEvento.CLIC, x, y));
    }

    public void solicitarTrazo(double x, double y){
        if(isPausado() || isTerminado()) return;
        eventos.encolar(new EventoJuego(TipoEvento.TRAZO, x, y));
    }

    private void manejarClic(double x, double y){
        Caramelo c = escenario.getCaramelo();
        if(c.enBurbuja && Math.hypot(x - c.x, y - c.y) <= Burbuja.RADIO + 14){
            reventarBurbuja();
            return;
        }
        cortarBajo(x, y);
    }

    private void cortarBajo(double x, double y){
        for(Cuerda r : escenario.cuerdas){
            SegmentoCuerda s = r.buscarSegmento(x, y, 16);
            if(s != null){ cortar(r, s); return; }
        }
    }

    private void cortar(Cuerda r, SegmentoCuerda s){
        Caramelo c = escenario.getCaramelo();
        r.cortarEn(s);
        cortes.push(new Corte(r.getId(), tiempoUsado, c.x, c.y));
        movimientoActivo = true;
        emitir(TipoEvento.CORTE, c);
    }

    private void reventarBurbuja(){
        Caramelo c = escenario.getCaramelo();
        c.enBurbuja = false;
        if(burbujaActiva != null) burbujaActiva.reventar();
        burbujaActiva = null;
        emitir(TipoEvento.BURBUJA_REVIENTA, c);
    }

    public void cortarPorId(String id){
        synchronized(candado){
            for(Cuerda r : escenario.cuerdas){
                if(r.getId().equals(id) && !r.isCortada()){ cortar(r, r.buscarSegmentoInicial()); return; }
            }
        }
    }

    public void reventarActiva(){
        synchronized(candado){ if(escenario.getCaramelo().enBurbuja) reventarBurbuja(); }
    }

    public void procesarEventos(){
        EventoJuego ev;
        while((ev = eventos.tomar()) != null){
            synchronized(candado){ aplicar(ev); }
        }
    }

    private void aplicar(EventoJuego ev){
        TipoEvento t = ev.getTipo();
        if(terminado) return;
        if(t == TipoEvento.CLIC){ manejarClic(ev.getX(), ev.getY()); return; }
        if(t == TipoEvento.TRAZO){ cortarBajo(ev.getX(), ev.getY()); return; }
        if(t.getEfecto() != null && audio != null) audio.reproducir(t.getEfecto());
        if(t.getClaveMensaje() != null) mensajes.agregar(Textos.t(t.getClaveMensaje()));
        puntajeParcial += t.getPuntos();
        if(t == TipoEvento.META) victoria();
        else if(t == TipoEvento.TIEMPO) derrota("msg.tiempo");
        else if(t.quitaVida()) perderVida();
    }

    private void perderVida(){
        vidas--;
        fallos++;
        if(vidas <= 0){
            derrota("msg.sinvidas");
        }else{
            mensajes.agregar(Textos.t("msg.vida", vidas));
            Corte ultimo = cortes.peek();
            if(ultimo != null){
                mensajes.agregar(Textos.t("msg.ultimocorte", ultimo.getIdCuerda(), String.format(Locale.US, "%.1f", ultimo.getSegundos())));
            }
            if(oyente != null) oyente.alPerderVida(vidas);
            reiniciarEscena();
        }
    }

    private void victoria(){
        terminado = true;
        int estrellas = escenario.estrellasRecogidas();
        int puntaje = nivel.puntajeFinal(estrellas, tiempoRestante, fallos);
        if(oyente != null) oyente.alVictoria(armarResultado(true, estrellas, puntaje));
    }

    private void derrota(String claveMotivo){
        terminado = true;
        if(oyente != null) oyente.alDerrota(claveMotivo, armarResultado(false, escenario.estrellasRecogidas(), 0));
    }

    private ResultadoIntento armarResultado(boolean gano, int estrellas, int puntaje){
        List<String> lista = new ArrayList<String>();
        while(!cortes.estaVacia()){
            Corte c = cortes.pop();
            lista.add(Textos.t("corte.linea", c.getIdCuerda(), String.format(Locale.US, "%.1f", c.getSegundos())));
        }
        return new ResultadoIntento(nivel.getNumero(), gano, estrellas, tiempoUsado, fallos, puntaje, lista);
    }

    public void restarTiempo(double segundos){
        synchronized(candado){
            if(pausado || terminado) return;
            tiempoRestante -= segundos;
            tiempoUsado += segundos;
            if(tiempoRestante <= 0){
                tiempoRestante = 0;
                if(!tiempoAgotadoEmitido){
                    tiempoAgotadoEmitido = true;
                    eventos.encolar(new EventoJuego(TipoEvento.TIEMPO, 0, 0));
                }
            }
        }
    }

    @Override
    public boolean verificarVictoria(){
        synchronized(candado){ return escenario.getPersonaje().atrapa(escenario.getCaramelo()); }
    }

    @Override
    public void dibujar(Graphics2D g){
        synchronized(candado){
            for(Dibujable d : escenario.enOrdenDeDibujo()) d.dibujar(g);
        }
    }

    public int getVidas(){ synchronized(candado){ return vidas; } }
    public int getFallos(){ synchronized(candado){ return fallos; } }
    public int getPuntajeParcial(){ synchronized(candado){ return puntajeParcial; } }
    public double getTiempoRestante(){ synchronized(candado){ return tiempoRestante; } }
    public double getTiempoUsado(){ synchronized(candado){ return tiempoUsado; } }
    public int getEstrellasRecogidas(){ synchronized(candado){ return escenario.estrellasRecogidas(); } }
    public double getRelojMovimiento(){ synchronized(candado){ return reloj; } }
    public Caramelo getCaramelo(){ synchronized(candado){ return escenario.getCaramelo(); } }
}
