package cuttherope.juego;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

public class ObstaculoMovil extends Obstaculo {
    private final double cx, cy, amplitud, periodo, instanteExtremo;
    private final int lado;
    private final boolean horizontal;
    private final double medioAncho, medioAlto;
    private final Rectangle2D.Double zona = new Rectangle2D.Double();

    public ObstaculoMovil(double cx, double cy, boolean horizontal, double amplitud, double periodo,
                          double instanteExtremo, int lado){
        super(cx, cy);
        this.cx = cx;
        this.cy = cy;
        this.horizontal = horizontal;
        this.amplitud = amplitud;
        this.periodo = periodo;
        this.instanteExtremo = instanteExtremo;
        this.lado = lado;
        this.medioAncho = horizontal ? 24 : 10;
        this.medioAlto = horizontal ? 10 : 24;
        actualizar(0);
    }

    @Override
    public void actualizar(double reloj){
        double desplazamiento = lado * amplitud * Math.cos(2 * Math.PI * (reloj - instanteExtremo) / periodo);
        x = horizontal ? cx + desplazamiento : cx;
        y = horizontal ? cy : cy + desplazamiento;
        zona.setRect(x - medioAncho, y - medioAlto, medioAncho * 2, medioAlto * 2);
    }

    @Override public Rectangle2D.Double zona(){ return zona; }
    @Override public boolean esLetal(){ return false; }

    @Override
    public void dibujar(Graphics2D g){
        double ax = horizontal ? cx - amplitud : cx, ay = horizontal ? cy : cy - amplitud;
        double bx = horizontal ? cx + amplitud : cx, by = horizontal ? cy : cy + amplitud;
        g.setColor(new Color(0x3E3873));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{3, 5}, 0));
        g.drawLine((int) ax, (int) ay, (int) bx, (int) by);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(0x3E3873 + 0x40000000, true));
        g.drawRoundRect((int) (ax - medioAncho), (int) (ay - medioAlto), (int) (medioAncho * 2), (int) (medioAlto * 2), 6, 6);
        g.drawRoundRect((int) (bx - medioAncho), (int) (by - medioAlto), (int) (medioAncho * 2), (int) (medioAlto * 2), 6, 6);
        if(Sprites.dibujar(g, "movil", x, y, (int) (medioAncho * 2), (int) (medioAlto * 2))) return;
        g.setColor(new Color(0x7B72C9));
        g.fillRoundRect((int) zona.x, (int) zona.y, (int) zona.width, (int) zona.height, 6, 6);
        g.setColor(new Color(0x3E3873));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect((int) zona.x, (int) zona.y, (int) zona.width, (int) zona.height, 6, 6);
    }
}
