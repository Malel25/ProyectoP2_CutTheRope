package cuttherope.juego;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

public class ObstaculoFijo extends Obstaculo {
    private final Rectangle2D.Double zona;

    public ObstaculoFijo(double x0, double y0, double x1, double y1){
        super((x0 + x1) / 2, (y0 + y1) / 2);
        zona = new Rectangle2D.Double(x0, y0, x1 - x0, y1 - y0);
    }

    @Override public Rectangle2D.Double zona(){ return zona; }
    @Override public boolean esLetal(){ return false; }

    @Override
    public void dibujar(Graphics2D g){
        if(Sprites.dibujar(g, "bloque", x, y, (int) zona.width, (int) zona.height)) return;
        g.setColor(new Color(0x9A8F80));
        g.fillRoundRect((int) zona.x, (int) zona.y, (int) zona.width, (int) zona.height, 8, 8);
        g.setColor(new Color(0xB9AFA0));
        g.fillRoundRect((int) zona.x, (int) zona.y, (int) zona.width, 7, 6, 6);
        g.setColor(new Color(0x5E564B));
        g.drawRoundRect((int) zona.x, (int) zona.y, (int) zona.width, (int) zona.height, 8, 8);
    }
}
