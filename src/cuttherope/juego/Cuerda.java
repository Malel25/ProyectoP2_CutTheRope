package cuttherope.juego;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public class Cuerda implements Dibujable {
    public static final int SEGMENTOS = 10;
    private static final double GRAVEDAD_VISUAL = 900;

    private final String id;
    private final Gancho ancla;
    private final double longitud;
    private final SegmentoCuerda primero;
    private boolean cortada;
    private int conectadosTrasCorte;
    private long instanteCorte;

    public Cuerda(String id, Gancho ancla, double longitud){
        this.id = id;
        this.ancla = ancla;
        this.longitud = longitud;

        SegmentoCuerda cadena = null;
        for(int i = 0; i < SEGMENTOS; i++) cadena = new SegmentoCuerda(cadena);
        this.primero = cadena;
    }

    public String getId(){ return id; }
    public Gancho getAncla(){ return ancla; }
    public double getLongitud(){ return longitud; }
    public boolean isCortada(){ return cortada; }

    public void actualizarGeometria(Caramelo c){
        if(cortada) return;
        double ax = ancla.getX(), ay = ancla.getY();
        double d = Math.hypot(c.getX() - ax, c.getY() - ay);
        double comba = Math.sqrt(0.375 * d * Math.max(0, longitud - d));
        int i = 0;
        for(SegmentoCuerda s = primero; s != null; s = s.siguiente, i++){
            double t0 = i / (double) SEGMENTOS, t1 = (i + 1) / (double) SEGMENTOS;
            s.xa = ax + (c.getX() - ax) * t0;
            s.ya = ay + (c.getY() - ay) * t0 + comba * 4 * t0 * (1 - t0);
            s.xb = ax + (c.getX() - ax) * t1;
            s.yb = ay + (c.getY() - ay) * t1 + comba * 4 * t1 * (1 - t1);
        }
    }

    public SegmentoCuerda buscarSegmento(double px, double py, double tolerancia){
        if(cortada) return null;
        for(SegmentoCuerda s = primero; s != null; s = s.siguiente){
            if(s.distanciaAlPunto(px, py) <= tolerancia) return s;
        }
        return null;
    }

    public SegmentoCuerda buscarSegmentoInicial(){ return primero; }

    public int cortarEn(SegmentoCuerda segmento){
        cortada = true;
        instanteCorte = System.nanoTime();
        int sueltos = propagarCorte(segmento);
        conectadosTrasCorte = contarConectados(primero);
        return sueltos;
    }

    private int propagarCorte(SegmentoCuerda s){
        if(s == null) return 0;
        s.desprendido = true;
        return 1 + propagarCorte(s.siguiente);
    }

    private int contarConectados(SegmentoCuerda s){
        if(s == null || s.desprendido) return 0;
        return 1 + contarConectados(s.siguiente);
    }

    public int getConectadosTrasCorte(){ return conectadosTrasCorte; }

    @Override
    public void dibujar(Graphics2D g){
        g.setColor(new Color(0x8B5A2B));
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if(!cortada){
            for(SegmentoCuerda s = primero; s != null; s = s.siguiente){
                g.drawLine((int) s.xa, (int) s.ya, (int) s.xb, (int) s.yb);
            }
            return;
        }
        double seg = (System.nanoTime() - instanteCorte) / 1e9;

        double largo = conectadosTrasCorte * longitud / SEGMENTOS;
        double balanceo = 8 * Math.sin(seg * 7) * Math.exp(-seg * 2);
        g.drawLine((int) ancla.getX(), (int) ancla.getY(), (int) (ancla.getX() + balanceo), (int) (ancla.getY() + largo * 0.6));

        if(seg < 1.0){
            float alfa = (float) (1.0 - seg);
            g.setColor(new Color(0x8B, 0x5A, 0x2B, (int) (alfa * 255)));
            double caida = 0.5 * GRAVEDAD_VISUAL * seg * seg;
            for(SegmentoCuerda s = primero; s != null; s = s.siguiente){
                if(s.desprendido) g.drawLine((int) s.xa, (int) (s.ya + caida), (int) s.xb, (int) (s.yb + caida));
            }
        }
    }
}
