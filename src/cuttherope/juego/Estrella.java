package cuttherope.juego;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

public class Estrella extends ElementoJuego {
    public static final double RADIO_RECOGER = 30;
    private boolean recogida;

    public Estrella(double x, double y){ super(x, y); }

    public boolean isRecogida(){ return recogida; }

    public boolean intentarRecoger(Caramelo c){
        if(!recogida && distanciaA(c.getX(), c.getY()) < RADIO_RECOGER){
            recogida = true;
            return true;
        }
        return false;
    }

    @Override
    public void dibujar(Graphics2D g){
        if(recogida) return;
        if(Sprites.dibujar(g, "estrella", x, y, 44, 44)) return;
        int[] px = new int[10], py = new int[10];
        for(int i = 0; i < 10; i++){
            double r = (i % 2 == 0) ? 20 : 8.5;
            double a = -Math.PI / 2 + i * Math.PI / 5;
            px[i] = (int) (x + r * Math.cos(a));
            py[i] = (int) (y + r * Math.sin(a));
        }
        g.setColor(new Color(0xF2B705));
        g.fill(new Polygon(px, py, 10));
        g.setColor(new Color(0xB07A00));
        g.draw(new Polygon(px, py, 10));
    }
}
