package cuttherope.util;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public final class Estilo {
    public static final Color FONDO = new Color(0xF1E4C8);
    public static final Color PANEL = new Color(0xFFF8E8);
    public static final Color BORDE = new Color(0xD9C39A);
    public static final Color TEXTO = new Color(0x3B2A1A);
    public static final Color ACENTO = new Color(0xB3420B);
    public static final Color TURQUESA = new Color(0x3FA7A0);
    public static final Color ERROR = new Color(0xB3261E);
    public static final Color OK = new Color(0x2E7D32);

    public static final Font TITULO = new Font("SansSerif", Font.BOLD, 30);
    public static final Font SUBTITULO = new Font("SansSerif", Font.BOLD, 18);
    public static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 15);
    public static final Font NEGRITA = new Font("SansSerif", Font.BOLD, 15);

    private Estilo(){ }

    public static JButton boton(String texto, ActionListener accion){
        JButton b = new JButton(texto);
        b.setFont(NEGRITA);
        b.setForeground(Color.WHITE);
        b.setBackground(ACENTO);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        b.addActionListener(accion);
        return b;
    }

    public static JLabel titulo(String texto){
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(TITULO);
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel etiqueta(String texto){
        JLabel l = new JLabel(texto);
        l.setFont(NORMAL);
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel mensaje(boolean error){
        JLabel l = new JLabel(" ");
        l.setFont(NEGRITA);
        l.setForeground(error ? ERROR : OK);
        return l;
    }

    public static JPanel tarjeta(){
        JPanel p = new JPanel();
        p.setBackground(PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 2, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        return p;
    }

    public static void campo(JTextField c){
        c.setFont(NORMAL);
        c.setPreferredSize(new Dimension(240, 32));
        c.setMaximumSize(new Dimension(300, 32));
    }
}
