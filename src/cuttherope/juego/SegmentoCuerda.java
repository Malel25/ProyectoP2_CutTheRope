package cuttherope.juego;

public class SegmentoCuerda {
    double xa, ya, xb, yb;
    boolean desprendido;
    final SegmentoCuerda siguiente;

    SegmentoCuerda(SegmentoCuerda siguiente){ this.siguiente = siguiente; }

    double distanciaAlPunto(double px, double py){
        double dx = xb - xa, dy = yb - ya;
        double largo2 = dx * dx + dy * dy;
        double t = largo2 == 0 ? 0 : Math.max(0, Math.min(1, ((px - xa) * dx + (py - ya) * dy) / largo2));
        return Math.hypot(px - (xa + t * dx), py - (ya + t * dy));
    }
}
