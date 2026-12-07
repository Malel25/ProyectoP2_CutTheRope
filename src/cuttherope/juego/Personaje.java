package cuttherope.juego;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

public class Personaje extends ElementoJuego {
    public static final double ALTURA_BOCA = 470;
    public static final double TOLERANCIA_X = 40;

    public Personaje(double x, double y){ super(x, y); }

    public boolean atrapa(Caramelo c){
        return !c.isEnBurbuja() && c.getY() >= ALTURA_BOCA && Math.abs(c.getX() - x) <= TOLERANCIA_X;
    }

    @Override
    public void dibujar(Graphics2D g){
        if(Sprites.dibujar(g, "personaje", x, y, 90, 90)) return;
        int cx = (int) x, cy = (int) y;
        Color cuerpo = new Color(0x3FA7A0);
        g.setColor(cuerpo);
        g.fill(new Polygon(new int[]{cx - 26, cx - 34, cx - 14}, new int[]{cy - 26, cy - 46, cy - 32}, 3));
        g.fill(new Polygon(new int[]{cx + 26, cx + 34, cx + 14}, new int[]{cy - 26, cy - 46, cy - 32}, 3));
        g.fillOval(cx - 38, cy - 34, 76, 68);
        g.setColor(Color.WHITE);
        g.fillOval(cx - 23, cy - 19, 18, 18);
        g.fillOval(cx + 5, cy - 19, 18, 18);
        g.setColor(new Color(0x2B1B0E));
        g.fillOval(cx - 16, cy - 13, 8, 8);
        g.fillOval(cx + 8, cy - 13, 8, 8);
        g.fillArc(cx - 18, cy - 4, 36, 30, 180, 180);
        g.setColor(new Color(0xE86A6A));
        g.fillOval(cx - 8, cy + 11, 16, 9);
    }
}
