package cuttherope.juego;

import java.awt.geom.Rectangle2D;

public abstract class Obstaculo extends ElementoJuego {
    private static final double ELASTICIDAD = 0.35;

    protected Obstaculo(double x, double y){ super(x, y); }

    public abstract Rectangle2D.Double zona();

    public abstract boolean esLetal();

    public boolean choca(Caramelo c){
        Rectangle2D.Double r = zona();
        double px = Math.max(r.getMinX(), Math.min(c.getX(), r.getMaxX()));
        double py = Math.max(r.getMinY(), Math.min(c.getY(), r.getMaxY()));
        return Math.hypot(c.getX() - px, c.getY() - py) < Caramelo.RADIO;
    }

    public void rebotar(Caramelo c){
        Rectangle2D.Double r = zona();
        double px = Math.max(r.getMinX(), Math.min(c.x, r.getMaxX()));
        double py = Math.max(r.getMinY(), Math.min(c.y, r.getMaxY()));
        double dx = c.x - px, dy = c.y - py, d = Math.hypot(dx, dy);
        double nx, ny, penetracion;
        if(d < 1e-6){
            double izq = c.x - r.getMinX(), der = r.getMaxX() - c.x, arr = c.y - r.getMinY(), aba = r.getMaxY() - c.y;
            double min = Math.min(Math.min(izq, der), Math.min(arr, aba));
            nx = min == izq ? -1 : min == der ? 1 : 0;
            ny = min == arr ? -1 : min == aba ? 1 : 0;
            penetracion = Caramelo.RADIO + min;
        }else{
            nx = dx / d;
            ny = dy / d;
            penetracion = Caramelo.RADIO - d;
        }
        c.x += nx * penetracion;
        c.y += ny * penetracion;
        double vn = c.vx * nx + c.vy * ny;
        if(vn < 0){
            c.vx -= (1 + ELASTICIDAD) * vn * nx;
            c.vy -= (1 + ELASTICIDAD) * vn * ny;
        }
    }
}
