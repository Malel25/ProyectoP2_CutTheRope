package cuttherope.juego;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.Rectangle2D;

public class Picos extends Obstaculo {
    private final Rectangle2D.Double zona;
    private final boolean haciaAbajo;

    public Picos(double x0, double y0, double x1, double y1, boolean haciaAbajo){
        super((x0 + x1) / 2, (y0 + y1) / 2);
        this.zona = new Rectangle2D.Double(x0, y0, x1 - x0, y1 - y0);
        this.haciaAbajo = haciaAbajo;
    }

    @Override public Rectangle2D.Double zona(){ return zona; }
    @Override public boolean esLetal(){ return true; }

    @Override
    public void dibujar(Graphics2D g){
        if(Sprites.dibujar(g, "picos", x, y, (int) zona.width, (int) zona.height)) return;
        double diente = 11;
        int n = (int) Math.max(1, Math.round(zona.width / diente));
        double w = zona.width / n;
        g.setColor(new Color(0x7A1C12));
        for(int i = 0; i < n; i++){
            int xa = (int) (zona.x + i * w), xb = (int) (zona.x + (i + 1) * w), xm = (xa + xb) / 2;
            int yBase = (int) (haciaAbajo ? zona.y : zona.y + zona.height);
            int yPunta = (int) (haciaAbajo ? zona.y + zona.height : zona.y);
            g.fill(new Polygon(new int[]{xa, xm, xb}, new int[]{yBase, yPunta, yBase}, 3));
        }
    }
}
