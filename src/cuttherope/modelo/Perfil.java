package cuttherope.modelo;

import cuttherope.datos.Seguridad;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDateTime;
import javax.imageio.ImageIO;

public class Perfil implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String usuario;
    private String nombreCompleto;
    private String sal;
    private String claveHash;
    private final LocalDateTime fechaRegistro;
    private LocalDateTime ultimaSesion;
    private LocalDateTime sesionAnterior;
    private Avatar avatar = Avatar.GUMI;
    private byte[] imagenPropia;
    private transient BufferedImage imagenCache;

    public Perfil(String usuario, String nombreCompleto, String clave){
        this.usuario = usuario;
        this.nombreCompleto = nombreCompleto;
        this.fechaRegistro = LocalDateTime.now();
        this.ultimaSesion = fechaRegistro;
        cambiarClave(clave);
    }

    public String getUsuario(){ return usuario; }
    public String getNombreCompleto(){ return nombreCompleto; }
    public LocalDateTime getFechaRegistro(){ return fechaRegistro; }
    public LocalDateTime getUltimaSesion(){ return ultimaSesion; }
    public LocalDateTime getSesionAnterior(){ return sesionAnterior; }
    public Avatar getAvatar(){ return avatar; }

    public void setNombreCompleto(String n){ nombreCompleto = n; }

    public void setAvatar(Avatar a){
        avatar = a;
        imagenPropia = null;
        imagenCache = null;
    }

    public boolean tieneImagenPropia(){ return imagenPropia != null; }
    public byte[] getImagenPropia(){ return imagenPropia; }

    public void setImagenPropia(byte[] png){
        imagenPropia = png;
        imagenCache = null;
    }

    public BufferedImage getImagen(){
        if(imagenPropia == null) return null;
        if(imagenCache == null){
            try{
                imagenCache = ImageIO.read(new ByteArrayInputStream(imagenPropia));
            }catch(IOException e){
                imagenPropia = null;
            }
        }
        return imagenCache;
    }

    public void dibujarAvatar(Graphics2D g, int cx, int cy, int r){
        BufferedImage img = getImagen();
        if(img == null) avatar.dibujar(g, cx, cy, r);
        else dibujarCircular(g, img, cx, cy, r * 9 / 8);
    }

    public static void dibujarCircular(Graphics2D g, BufferedImage img, int cx, int cy, int r){
        Shape anterior = g.getClip();
        g.setClip(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
        g.drawImage(img, cx - r, cy - r, 2 * r, 2 * r, null);
        g.setClip(anterior);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(Math.max(2f, r / 12f)));
        g.drawOval(cx - r, cy - r, 2 * r, 2 * r);
    }

    public final void cambiarClave(String claveNueva){
        sal = Seguridad.nuevaSal();
        claveHash = Seguridad.hash(claveNueva, sal);
    }

    public boolean claveCorrecta(String clave){ return Seguridad.coincide(clave, sal, claveHash); }

    public void marcarInicioSesion(){
        sesionAnterior = ultimaSesion;
        ultimaSesion = LocalDateTime.now();
    }
}
