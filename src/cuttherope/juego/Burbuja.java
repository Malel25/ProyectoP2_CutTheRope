package cuttherope.juego;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public class Burbuja extends ElementoJuego {
    public static final double RADIO = 38;
    private boolean capturando;
    private boolean usada;

    public Burbuja(double x, double y){ super(x, y); }

    public boolean isUsada(){ return usada; }
    public boolean isCapturando(){ return capturando; }

    public boolean intentarCapturar(Caramelo c){
        if(!usada && distanciaA(c.getX(), c.getY()) < RADIO + Caramelo.RADIO){
            usada = true;
            capturando = true;
            return true;
        }
        return false;
    }

    public void seguir(Caramelo c){ x = c.getX(); y = c.getY(); }

    public void reventar(){ capturando = false; }

    @Override
    public void dibujar(Graphics2D g){
        if(usada && !capturando) return;
        if(Sprites.dibujar(g, "burbuja", x, y, (int) (RADIO * 2), (int) (RADIO * 2))) return;
        g.setColor(new Color(0xBFE6F5 + 0x66000000, true));
        g.fillOval((int) (x - RADIO), (int) (y - RADIO), (int) (RADIO * 2), (int) (RADIO * 2));
        g.setColor(new Color(0x2C7FA6));
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{5, 3}, 0));
        g.drawOval((int) (x - RADIO), (int) (y - RADIO), (int) (RADIO * 2), (int) (RADIO * 2));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine((int) x, (int) y + 12, (int) x, (int) y - 14);
        g.drawLine((int) x - 8, (int) y - 6, (int) x, (int) y - 15);
        g.drawLine((int) x + 8, (int) y - 6, (int) x, (int) y - 15);
    }
}
