package cuttherope.juego;

import java.awt.Color;
import java.awt.Graphics2D;

public class Gancho extends ElementoJuego {
    public Gancho(double x, double y){ super(x, y); }

    @Override
    public void dibujar(Graphics2D g){
        if(Sprites.dibujar(g, "gancho", x, y, 28, 28)) return;
        g.setColor(new Color(0x3B2A1A));
        g.fillOval((int) x - 10, (int) y - 10, 20, 20);
        g.setColor(new Color(0xF4E9D3));
        g.fillOval((int) x - 4, (int) y - 4, 8, 8);
    }
}
