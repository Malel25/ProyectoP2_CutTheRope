package cuttherope.juego;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

public class Caramelo extends ElementoJuego {
    public static final double RADIO = 20;

    double vx;
    double vy;
    boolean enBurbuja;

    public Caramelo(double x, double y){ super(x, y); }

    public double getVx(){ return vx; }
    public double getVy(){ return vy; }
    public boolean isEnBurbuja(){ return enBurbuja; }

    @Override
    public void dibujar(Graphics2D g){
        if(Sprites.dibujar(g, "caramelo", x, y, 70, 46)) return;
        int cx = (int) x, cy = (int) y;
        g.setColor(new Color(0xC2185B));
        g.fill(new Polygon(new int[]{cx - 20, cx - 34, cx - 34}, new int[]{cy, cy - 9, cy + 9}, 3));
        g.fill(new Polygon(new int[]{cx + 20, cx + 34, cx + 34}, new int[]{cy, cy - 9, cy + 9}, 3));
        g.setColor(new Color(0xF06292));
        g.fillOval(cx - 20, cy - 20, 40, 40);
        g.setColor(new Color(0x8E2A55));
        g.drawOval(cx - 20, cy - 20, 40, 40);
        g.setColor(new Color(0xFFD1E3));
        g.fillOval(cx - 11, cy - 11, 22, 22);
    }
}
