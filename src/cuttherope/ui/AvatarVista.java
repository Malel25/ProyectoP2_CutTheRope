package cuttherope.ui;

import cuttherope.modelo.Avatar;
import cuttherope.util.Estilo;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import cuttherope.modelo.Perfil;
import javax.swing.JComponent;

public class AvatarVista extends JComponent {
    private Avatar avatar;
    private boolean resaltado;
    private BufferedImage imagen;

    public AvatarVista(Avatar avatar, int tamano){
        this.avatar = avatar;
        setPreferredSize(new Dimension(tamano, tamano));
        setMinimumSize(new Dimension(tamano, tamano));
        setOpaque(false);
    }

    public void setAvatar(Avatar a){ avatar = a; repaint(); }
    public Avatar getAvatar(){ return avatar; }
    public void setImagen(BufferedImage i){ imagen = i; repaint(); }
    public void setResaltado(boolean r){ resaltado = r; repaint(); }

    @Override
    protected void paintComponent(Graphics gr){
        Graphics2D g = (Graphics2D) gr.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(), r = Math.min(w, h) * 5 / 14;
        if(resaltado){
            g.setColor(Estilo.ACENTO);
            g.setStroke(new BasicStroke(4f));
            g.drawRoundRect(2, 2, w - 5, h - 5, 18, 18);
        }
        if(imagen != null) Perfil.dibujarCircular(g, imagen, w / 2, h / 2 + r / 6, r * 9 / 8);
        else avatar.dibujar(g, w / 2, h / 2 + r / 6, r);
        g.dispose();
    }
}
