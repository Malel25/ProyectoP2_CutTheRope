package cuttherope.ui;

import cuttherope.Contexto;
import cuttherope.audio.EfectoSonido;
import cuttherope.audio.Pista;
import cuttherope.util.Estilo;
import cuttherope.util.Textos;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public abstract class Pantalla extends JPanel {
    protected final Contexto ctx;
    protected final JPanel contenido = new JPanel();
    protected final JLabel banner = new JLabel(" ", SwingConstants.CENTER);
    private final Timer relojBanner;

    protected Pantalla(Contexto ctx){
        super(new BorderLayout());
        this.ctx = ctx;
        setBackground(Estilo.FONDO);
        contenido.setOpaque(false);
        banner.setFont(Estilo.NEGRITA);
        banner.setForeground(Estilo.ACENTO);
        banner.setBorder(BorderFactory.createEmptyBorder(6, 0, 10, 0));
        add(contenido, BorderLayout.CENTER);
        add(banner, BorderLayout.SOUTH);

        relojBanner = new Timer(250, e -> {
            for(String clave : ctx.getRepositorio().tomarAvisos()) ctx.getMensajes().agregar(Textos.t(clave));
            String m = ctx.getMensajes().actual();
            banner.setText(m == null ? " " : m);
        });
    }

    protected abstract void construir();

    public void mostrar(){
        contenido.removeAll();
        construir();
        contenido.revalidate();
        contenido.repaint();
        relojBanner.start();
    }

    public void ocultar(){ relojBanner.stop(); }

    public void liberar(){ relojBanner.stop(); }

    protected String t(String clave, Object... args){ return Textos.t(clave, args); }

    protected void musica(Pista pista){ ctx.getAudio().cambiarPista(pista); }

    protected JButton boton(String texto, Runnable accion){
        return Estilo.boton(texto, e -> {
            ctx.getAudio().reproducir(EfectoSonido.CLIC);
            accion.run();
        });
    }

    protected JPanel columna(){
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    protected <C extends JComponent> C centrar(C c){
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }

    protected Component espacio(int alto){ return Box.createRigidArea(new Dimension(0, alto)); }
}
