package cuttherope.juego;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

public final class Sprites {
    private static final File CARPETA = new File("recursos/sprites");
    private static final Map<String, BufferedImage> CACHE = new HashMap<String, BufferedImage>();

    private Sprites(){ }

    private static synchronized BufferedImage cargar(String nombre){
        if(CACHE.containsKey(nombre)) return CACHE.get(nombre);
        BufferedImage img = null;
        File f = new File(CARPETA, nombre + ".png");
        if(f.isFile()){
            try{ img = ImageIO.read(f); }catch(Exception e){ img = null; }
        }
        CACHE.put(nombre, img);
        return img;
    }

    public static boolean dibujar(Graphics2D g, String nombre, double cx, double cy, int ancho, int alto){
        BufferedImage img = cargar(nombre);
        if(img == null) return false;
        g.drawImage(img, (int) (cx - ancho / 2.0), (int) (cy - alto / 2.0), ancho, alto, null);
        return true;
    }
}
