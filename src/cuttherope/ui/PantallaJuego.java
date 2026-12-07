package cuttherope.ui;

import cuttherope.Contexto;
import cuttherope.audio.EfectoSonido;
import cuttherope.hilos.HiloGuardado;
import cuttherope.hilos.HiloLogica;
import cuttherope.hilos.HiloTemporizador;
import cuttherope.juego.CatalogoNiveles;
import cuttherope.juego.JuegoCutTheRope;
import cuttherope.juego.Nivel;
import cuttherope.juego.OyenteJuego;
import cuttherope.juego.ResultadoIntento;
import cuttherope.modelo.Partida;
import cuttherope.modelo.RegistroHistorial;
import cuttherope.modelo.ResultadoNivel;
import cuttherope.modelo.Sesion;
import cuttherope.util.Estilo;
import cuttherope.util.Formato;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class PantallaJuego extends Pantalla implements OyenteJuego {
    private static final Rectangle2D BOTON_PAUSA = new Rectangle2D.Double(676, 8, 28, 28);

    private final Partida partida;
    private final int indice;
    private final Nivel nivel;
    private JuegoCutTheRope juego;
    private HiloLogica logica;
    private HiloTemporizador temporizador;
    private HiloGuardado guardado;
    private Timer pintor;
    private PanelJuego panel;
    private boolean iniciada;
    private boolean enPausa;
    private long marcaTiempo;
    private volatile long destelloHasta;

    public PantallaJuego(Contexto ctx, Partida partida, int indice){
        super(ctx);
        this.partida = partida;
        this.indice = indice;
        this.nivel = CatalogoNiveles.porNumero(indice + 1);
    }

    @Override
    protected void construir(){
        if(iniciada) return;
        iniciada = true;
        banner.setVisible(false);
        musica(nivel.getPista());
        juego = new JuegoCutTheRope(nivel, ctx.getAudio(), ctx.getMensajes());
        juego.setOyente(this);
        juego.iniciar();
        panel = new PanelJuego();
        contenido.setLayout(new BorderLayout());
        contenido.add(panel, BorderLayout.CENTER);
        iniciarHilos();
        pintor = new Timer(16, e -> { panel.repaint(); ajustarRitmoMusica(); });
        pintor.start();
    }

    private void iniciarHilos(){
        marcaTiempo = System.currentTimeMillis();
        logica = new HiloLogica(juego);
        temporizador = new HiloTemporizador(juego);
        guardado = new HiloGuardado(this::autoguardar, 10);
        logica.start();
        temporizador.start();
        guardado.start();
    }

    private void detenerHilos(){
        if(logica != null) logica.detener();
        if(temporizador != null) temporizador.detener();
        if(guardado != null) guardado.detener();
        logica = null;
        temporizador = null;
        guardado = null;
    }

    private void pausarHilos(){
        if(logica != null) logica.pausar();
        if(temporizador != null) temporizador.pausar();
        if(guardado != null) guardado.pausar();
    }

    private void reanudarHilos(){
        if(logica != null) logica.reanudar();
        if(temporizador != null) temporizador.reanudar();
        if(guardado != null) guardado.reanudar();
    }

    private synchronized void volcarTiempo(){
        long ahora = System.currentTimeMillis();
        if(!enPausa){
            double segundos = (ahora - marcaTiempo) / 1000.0;
            partida.sumarTiempo(segundos);
            ctx.getSesion().getEstadisticas().sumarTiempo(segundos);
        }
        marcaTiempo = ahora;
    }

    private void autoguardar(){
        volcarTiempo();
        guardarTodo();
    }

    private void guardarTodo(){
        try{
            Sesion s = ctx.getSesion();
            s.guardarPartida(partida);
            s.guardarEstadisticas();
        }catch(Exception e){
            ctx.getMensajes().agregar(t("err.escritura"));
        }
    }

    @Override
    public void liberar(){
        super.liberar();
        if(logica != null){
            detenerHilos();
            volcarTiempo();
            guardarTodo();
        }
        ctx.getAudio().setRitmo(1.0);
        if(pintor != null) pintor.stop();
    }

    private void ajustarRitmoMusica(){
        boolean apurado = !enPausa && !juego.isTerminado() && juego.getTiempoRestante() < 10;
        ctx.getAudio().setRitmo(apurado ? 1.25 : 1.0);
    }

    @Override
    public void alPerderVida(int vidasRestantes){
        destelloHasta = System.currentTimeMillis() + 350;
    }

    @Override
    public void alVictoria(ResultadoIntento r){
        SwingUtilities.invokeLater(() -> terminarConVictoria(r));
    }

    @Override
    public void alDerrota(String claveMotivo, ResultadoIntento r){
        SwingUtilities.invokeLater(() -> terminarConDerrota(claveMotivo, r));
    }

    private void terminarConVictoria(ResultadoIntento r){
        detenerHilos();
        volcarTiempo();
        ResultadoNivel previo = partida.getNivel(indice);
        boolean nuevoRecord = previo.getMejorPuntaje() > 0 && r.getPuntaje() > previo.getMejorPuntaje();
        int alcanzadoAntes = partida.getNivelAlcanzado();
        int ganancia = partida.registrarVictoria(indice, r.getEstrellas(), r.getPuntaje(), r.getSegundosUsados());
        ctx.getSesion().getEstadisticas().registrarIntento(
                new RegistroHistorial(nivel.getNumero(), true, r.getEstrellas(), r.getPuntaje(), r.getSegundosUsados()), ganancia);
        guardarTodo();

        if(nuevoRecord) ctx.getMensajes().agregar(t("msg.record"));
        if(partida.getNivelAlcanzado() > alcanzadoAntes) ctx.getMensajes().agregar(t("msg.desbloqueado", partida.getNivelAlcanzado()));

        StringBuilder resumen = new StringBuilder(t("fin.victoria", nivel.getNumero())).append("\n\n");
        resumen.append(t("fin.tiempo", Formato.tiempo(r.getSegundosUsados()))).append('\n');
        resumen.append(t("fin.fallos", r.getFallos())).append('\n');
        resumen.append(t("fin.estrellas", r.getEstrellas())).append('\n');
        resumen.append(t("fin.puntaje", r.getPuntaje())).append('\n');
        resumen.append(t("fin.cortes", r.getCortes().size()));
        for(String corte : r.getCortes()) resumen.append("\n  - ").append(corte);
        JOptionPane.showMessageDialog(this, resumen.toString(), t("fin.titulo"), JOptionPane.INFORMATION_MESSAGE);

        if(indice == CatalogoNiveles.cantidad() - 1){
            ctx.getMensajes().agregar(t("msg.final"));
            JOptionPane.showMessageDialog(this, t("fin.juegocompleto", partida.getPuntaje()), t("fin.titulo"), JOptionPane.INFORMATION_MESSAGE);
        }
        ctx.getNavegador().regresar();
    }

    private void terminarConDerrota(String claveMotivo, ResultadoIntento r){
        detenerHilos();
        volcarTiempo();
        partida.getNivel(indice).registrarDerrota();
        ctx.getSesion().getEstadisticas().registrarIntento(
                new RegistroHistorial(nivel.getNumero(), false, r.getEstrellas(), 0, r.getSegundosUsados()), 0);
        guardarTodo();
        String[] opciones = {t("fin.reintentar"), t("fin.mapa")};
        int eleccion = JOptionPane.showOptionDialog(this, t("fin.derrota", t(claveMotivo)), t("fin.titulo"),
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, opciones, opciones[0]);
        if(eleccion == 0){
            juego.iniciar();
            enPausa = false;
            iniciarHilos();
        }else{
            ctx.getNavegador().regresar();
        }
    }

    private void pausar(){
        if(enPausa || juego.isTerminado()) return;
        volcarTiempo();
        enPausa = true;
        juego.pausar();
        pausarHilos();
        int opcion;
        do{
            opcion = dialogoPausa();
            if(opcion == 2){
                JOptionPane.showMessageDialog(this, new PanelAudio(ctx, false), t("cfg.audio"), JOptionPane.PLAIN_MESSAGE);
            }
        }while(opcion == 2);

        if(opcion == 3){
            enPausa = false;
            detenerHilos();
            volcarTiempo();
            guardarTodo();
            ctx.getNavegador().regresar();
            return;
        }
        if(opcion == 1) juego.iniciar();
        enPausa = false;
        marcaTiempo = System.currentTimeMillis();
        juego.reanudar();
        reanudarHilos();
    }

    private int dialogoPausa(){
        Window dueno = SwingUtilities.getWindowAncestor(this);
        JDialog d = new JDialog(dueno, t("pausa.titulo"), Dialog.ModalityType.APPLICATION_MODAL);
        final int[] resultado = {0};
        JPanel p = columna();
        p.setBackground(Estilo.PANEL);
        p.setOpaque(true);
        p.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 30, 18, 30));
        String[] textos = {t("pausa.reanudar"), t("pausa.reiniciar"), t("pausa.audio"), t("pausa.salir")};
        for(int i = 0; i < textos.length; i++){
            final int op = i;
            p.add(centrar(Estilo.boton(textos[i], e -> { resultado[0] = op; d.dispose(); })));
            p.add(espacio(8));
        }
        d.setContentPane(p);
        d.pack();
        d.setLocationRelativeTo(this);
        d.setVisible(true);
        return resultado[0];
    }

    private class PanelJuego extends JPanel {
        private double escala = 1, desplazaX, desplazaY;

        private double ultimoX = Double.NaN, ultimoY;

        PanelJuego(){
            setBackground(new Color(0x2B1B0E));
            MouseAdapter raton = new MouseAdapter(){
                @Override public void mousePressed(MouseEvent e){
                    double x = (e.getX() - desplazaX) / escala, y = (e.getY() - desplazaY) / escala;
                    ultimoX = x;
                    ultimoY = y;
                    if(BOTON_PAUSA.contains(x, y)) pausar();
                    else juego.solicitarClic(x, y);
                }

                @Override public void mouseReleased(MouseEvent e){ ultimoX = Double.NaN; }

                @Override public void mouseDragged(MouseEvent e){
                    if(!ctx.getSesion().getPreferencias().getModoCorte().permiteArrastre() || Double.isNaN(ultimoX)) return;
                    double x = (e.getX() - desplazaX) / escala, y = (e.getY() - desplazaY) / escala;
                    int pasos = Math.max(1, (int) Math.ceil(Math.hypot(x - ultimoX, y - ultimoY) / 8));
                    for(int i = 1; i <= pasos; i++){
                        juego.solicitarTrazo(ultimoX + (x - ultimoX) * i / pasos, ultimoY + (y - ultimoY) * i / pasos);
                    }
                    ultimoX = x;
                    ultimoY = y;
                }
            };
            addMouseListener(raton);
            addMouseMotionListener(raton);
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "pausa");
            getActionMap().put("pausa", new AbstractAction(){
                @Override public void actionPerformed(ActionEvent e){ pausar(); }
            });
        }

        @Override
        protected void paintComponent(Graphics gr){
            super.paintComponent(gr);
            Graphics2D g = (Graphics2D) gr.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            escala = Math.min(getWidth() / (double) JuegoCutTheRope.ANCHO, getHeight() / (double) JuegoCutTheRope.ALTO);
            desplazaX = (getWidth() - JuegoCutTheRope.ANCHO * escala) / 2;
            desplazaY = (getHeight() - JuegoCutTheRope.ALTO * escala) / 2;
            g.translate(desplazaX, desplazaY);
            g.scale(escala, escala);
            g.clipRect(0, 0, JuegoCutTheRope.ANCHO, JuegoCutTheRope.ALTO);

            g.setPaint(new GradientPaint(0, 0, new Color(0xFBEFCF), 0, JuegoCutTheRope.ALTO, new Color(0xF2DDA8)));
            g.fillRect(0, 0, JuegoCutTheRope.ANCHO, JuegoCutTheRope.ALTO);
            g.setColor(new Color(0xD9B77E));
            g.fillRect(0, 532, JuegoCutTheRope.ANCHO, 28);
            juego.dibujar(g);
            if(System.currentTimeMillis() < destelloHasta){
                g.setColor(new Color(0xB3261E + 0x55000000, true));
                g.fillRect(0, 0, JuegoCutTheRope.ANCHO, JuegoCutTheRope.ALTO);
            }
            dibujarHud(g);
            String aviso = ctx.getMensajes().actual();
            if(aviso != null){
                g.setFont(new Font("SansSerif", Font.BOLD, 20));
                int w = g.getFontMetrics().stringWidth(aviso) + 36;
                g.setColor(new Color(0x3B2A1A + 0xDD000000, true));
                g.fillRoundRect((JuegoCutTheRope.ANCHO - w) / 2, 58, w, 38, 20, 20);
                g.setColor(Color.WHITE);
                g.drawString(aviso, (JuegoCutTheRope.ANCHO - w) / 2 + 18, 84);
            }
            g.dispose();
        }

        private void dibujarHud(Graphics2D g){
            Sesion s = ctx.getSesion();
            g.setColor(new Color(0x3B2A1A));
            g.fillRect(0, 0, JuegoCutTheRope.ANCHO, 44);
            s.getPerfil().dibujarAvatar(g, 26, 25, 13);
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.setColor(new Color(0xF4E9D3));
            String nombre = s.getPerfil().getUsuario();
            g.drawString(nombre.length() > 9 ? nombre.substring(0, 9) : nombre, 46, 27);
            g.drawString(t("hud.nivel", nivel.getNumero()), 140, 27);
            g.setColor(new Color(0xF2B705));
            g.fillPolygon(estrellaPequena(236, 22));
            g.setColor(new Color(0xF4E9D3));
            g.drawString(juego.getEstrellasRecogidas() + "/3", 250, 27);
            for(int i = 0; i < JuegoCutTheRope.VIDAS; i++){
                g.setColor(i < juego.getVidas() ? new Color(0xE5484D) : new Color(0x6B5238));
                g.fillOval(300 + i * 24, 15, 11, 11);
                g.fillOval(309 + i * 24, 15, 11, 11);
                g.fillPolygon(new int[]{300 + i * 24, 320 + i * 24, 310 + i * 24}, new int[]{23, 23, 34}, 3);
            }
            double restante = juego.getTiempoRestante();
            g.setColor(restante < 10 ? new Color(0xFF8A80) : new Color(0xF4E9D3));
            g.drawString(Formato.tiempo(restante), 388, 27);
            g.setColor(new Color(0xF4E9D3));
            g.drawString(t("hud.fallos", juego.getFallos()), 450, 27);
            g.drawString(t("hud.puntos", partida.getPuntaje() + juego.getPuntajeParcial()), 550, 27);
            g.setColor(new Color(0xF4E9D3));
            g.fillRoundRect(676, 8, 28, 28, 6, 6);
            g.setColor(new Color(0x3B2A1A));
            g.fillRect(684, 15, 4, 14);
            g.fillRect(692, 15, 4, 14);
        }

        private Polygon estrellaPequena(int cx, int cy){
            int[] px = new int[10], py = new int[10];
            for(int i = 0; i < 10; i++){
                double r = (i % 2 == 0) ? 11 : 4.5, a = -Math.PI / 2 + i * Math.PI / 5;
                px[i] = (int) (cx + r * Math.cos(a));
                py[i] = (int) (cy + r * Math.sin(a));
            }
            return new Polygon(px, py, 10);
        }
    }
}
