package cuttherope.modelo;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

public enum Avatar {
    GUMI("Gumi", new Color(0x3FA7A0), Accesorio.OREJAS_PICOS),
    FRESA("Fresa", new Color(0xF06292), Accesorio.OREJAS_REDONDAS),
    NUBE("Nube", new Color(0x64B5F6), Accesorio.ANTENAS),
    BRASA("Brasa", new Color(0xFF8A3D), Accesorio.CUERNOS),
    UVA("Uva", new Color(0x9575CD), Accesorio.GORRO),
    LIMA("Lima", new Color(0x9CCC65), Accesorio.LENTES),
    SOL("Sol", new Color(0xFFCA28), Accesorio.CORONA),
    ROCA("Roca", new Color(0xA1887F), Accesorio.NINGUNO);

    private enum Accesorio { OREJAS_PICOS, OREJAS_REDONDAS, ANTENAS, CUERNOS, GORRO, LENTES, CORONA, NINGUNO }

    private final String nombre;
    private final Color color;
    private final Accesorio accesorio;

    Avatar(String nombre, Color color, Accesorio accesorio){
        this.nombre = nombre;
        this.color = color;
        this.accesorio = accesorio;
    }

    public String getNombre(){ return nombre; }

    public void dibujar(Graphics2D g, int cx, int cy, int r){
        g.setColor(color.darker());
        switch(accesorio){
            case OREJAS_PICOS:
                g.fill(new Polygon(new int[]{cx - r, cx - r / 4, cx - r * 3 / 4}, new int[]{cy - r / 4, cy - r * 3 / 4, cy - r * 3 / 2}, 3));
                g.fill(new Polygon(new int[]{cx + r, cx + r / 4, cx + r * 3 / 4}, new int[]{cy - r / 4, cy - r * 3 / 4, cy - r * 3 / 2}, 3));
                break;
            case OREJAS_REDONDAS:
                g.fillOval(cx - r - r / 4, cy - r - r / 6, r / 2 + r / 4, r / 2 + r / 4);
                g.fillOval(cx + r / 2, cy - r - r / 6, r / 2 + r / 4, r / 2 + r / 4);
                break;
            case ANTENAS:
                g.setStroke(new java.awt.BasicStroke(Math.max(2, r / 8f)));
                g.drawLine(cx - r / 2, cy - r + 2, cx - r / 2 - r / 5, cy - r * 3 / 2);
                g.drawLine(cx + r / 2, cy - r + 2, cx + r / 2 + r / 5, cy - r * 3 / 2);
                g.fillOval(cx - r / 2 - r / 3, cy - r * 3 / 2 - r / 6, r / 3, r / 3);
                g.fillOval(cx + r / 2 + r / 8, cy - r * 3 / 2 - r / 6, r / 3, r / 3);
                break;
            case CUERNOS:
                g.setColor(Color.WHITE);
                g.fill(new Polygon(new int[]{cx - r * 3 / 4, cx - r / 3, cx - r}, new int[]{cy - r / 2, cy - r + 2, cy - r * 3 / 2}, 3));
                g.fill(new Polygon(new int[]{cx + r * 3 / 4, cx + r / 3, cx + r}, new int[]{cy - r / 2, cy - r + 2, cy - r * 3 / 2}, 3));
                break;
            default:
                break;
        }
        g.setColor(color);
        g.fillOval(cx - r, cy - r, 2 * r, 2 * r);

        if(accesorio == Accesorio.GORRO){
            g.setColor(new Color(0xD32F2F));
            g.fill(new Polygon(new int[]{cx - r * 3 / 4, cx + r * 3 / 4, cx}, new int[]{cy - r / 2, cy - r / 2, cy - r * 3 / 2}, 3));
        }else if(accesorio == Accesorio.CORONA){
            g.setColor(new Color(0xF9A825));
            g.fill(new Polygon(new int[]{cx - r / 2, cx - r / 2, cx - r / 4, cx, cx + r / 4, cx + r / 2, cx + r / 2},
                    new int[]{cy - r + 2, cy - r * 3 / 2, cy - r - r / 6, cy - r * 3 / 2, cy - r - r / 6, cy - r * 3 / 2, cy - r + 2}, 7));
        }

        int ojo = Math.max(3, r / 3);
        g.setColor(Color.WHITE);
        g.fillOval(cx - r / 2 - ojo / 2, cy - r / 3 - ojo / 2, ojo + 2, ojo + 2);
        g.fillOval(cx + r / 2 - ojo / 2 - 2, cy - r / 3 - ojo / 2, ojo + 2, ojo + 2);
        g.setColor(new Color(0x2B1B0E));
        g.fillOval(cx - r / 2, cy - r / 3, ojo / 2 + 1, ojo / 2 + 1);
        g.fillOval(cx + r / 2 - 3, cy - r / 3, ojo / 2 + 1, ojo / 2 + 1);
        if(accesorio == Accesorio.LENTES){
            g.setStroke(new java.awt.BasicStroke(2f));
            g.drawOval(cx - r / 2 - ojo, cy - r / 3 - ojo / 2 - 2, ojo * 2, ojo * 2);
            g.drawOval(cx + r / 2 - ojo - 2, cy - r / 3 - ojo / 2 - 2, ojo * 2, ojo * 2);
        }
        g.setStroke(new java.awt.BasicStroke(Math.max(2f, r / 8f)));
        g.drawArc(cx - r / 2, cy, r, r / 2, 200, 140);
    }
}
