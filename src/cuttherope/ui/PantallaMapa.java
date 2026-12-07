package cuttherope.ui;

import cuttherope.Contexto;
import cuttherope.juego.CatalogoNiveles;
import cuttherope.juego.Nivel;
import cuttherope.modelo.EstadoNivel;
import cuttherope.modelo.Partida;
import cuttherope.modelo.ResultadoNivel;
import cuttherope.util.Estilo;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

public class PantallaMapa extends Pantalla {
    private static final double[][] POSICIONES = {
        {0.08, 0.72}, {0.21, 0.28}, {0.36, 0.72}, {0.50, 0.28}, {0.64, 0.72}, {0.79, 0.28}, {0.92, 0.66}
    };
    private static final int RADIO = 34;

    private final Partida partida;
    private MapaPanel mapa;

    public PantallaMapa(Contexto ctx, Partida partida){
        super(ctx);
        this.partida = partida;
    }

    @Override
    protected void construir(){
        musica(ctx.getSesion().getPreferencias().getPistaMapa());
        if(mapa != null) mapa.detener();
        contenido.setLayout(new BorderLayout(0, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(14, 30, 0, 30));
        JPanel arriba = columna();
        arriba.add(centrar(Estilo.titulo(t("mapa.titulo"))));
        JLabel info = Estilo.etiqueta(t("mapa.info", partida.getEspacio(), partida.getPuntaje()));
        arriba.add(centrar(info));
        contenido.add(arriba, BorderLayout.NORTH);
        mapa = new MapaPanel();
        contenido.add(mapa, BorderLayout.CENTER);
        JPanel abajo = new JPanel();
        abajo.setOpaque(false);
        abajo.add(boton(t("mapa.guardar"), () -> {
            try{ ctx.getSesion().guardarPartida(partida); ctx.getSesion().guardarEstadisticas(); }
            catch(Exception e){ ctx.getMensajes().agregar(t("err.escritura")); }
            ctx.getNavegador().regresar();
        }));
        contenido.add(abajo, BorderLayout.SOUTH);
    }

    @Override public void ocultar(){ super.ocultar(); if(mapa != null) mapa.detener(); }
    @Override public void liberar(){ super.liberar(); if(mapa != null) mapa.detener(); }

    private void jugarNivel(int indice){
        ResultadoNivel r = partida.getNivel(indice);
        if(!r.getEstado().esJugable()){
            ctx.getMensajes().agregar(t("mapa.bloqueado"));
            return;
        }
        ctx.getNavegador().ir(new PantallaJuego(ctx, partida, indice));
    }

    private class MapaPanel extends JPanel {
        private double fase;
        private final Timer animacion = new Timer(40, e -> { fase += 0.15; repaint(); });

        MapaPanel(){
            setOpaque(false);
            animacion.start();
            addMouseListener(new MouseAdapter(){
                @Override public void mouseClicked(MouseEvent e){
                    for(int i = 0; i < CatalogoNiveles.cantidad(); i++){
                        if(i < partida.getNivelAlcanzado() && posicion(i).distance(e.getPoint()) <= RADIO){
                            jugarNivel(i);
                            return;
                        }
                    }
                }
            });
        }

        void detener(){ animacion.stop(); }

        private Point2D posicion(int i){
            return new Point2D.Double(POSICIONES[i][0] * getWidth(), POSICIONES[i][1] * getHeight());
        }

        @Override
        protected void paintComponent(Graphics gr){
            Graphics2D g = (Graphics2D) gr.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0xE9D6AE));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
            int alcanzado = partida.getNivelAlcanzado();

            for(int i = 0; i + 1 < CatalogoNiveles.cantidad() && i < alcanzado; i++){
                Point2D a = posicion(i), b = posicion(i + 1);
                boolean iluminado = partida.getNivel(i + 1).getEstado() != EstadoNivel.BLOQUEADO;
                g.setStroke(iluminado ? new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
                        : new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{4, 10}, 0));
                g.setColor(iluminado ? new Color(0xF2B705) : new Color(0xA79B87));
                g.drawLine((int) a.getX(), (int) a.getY(), (int) b.getX(), (int) b.getY());
            }
            for(int i = 0; i < CatalogoNiveles.cantidad() && i <= alcanzado; i++) dibujarNodo(g, i, i == alcanzado);
            g.dispose();
        }

        private void dibujarNodo(Graphics2D g, int i, boolean misterio){
            Point2D p = posicion(i);
            int cx = (int) p.getX(), cy = (int) p.getY();
            ResultadoNivel r = partida.getNivel(i);
            Nivel nivel = CatalogoNiveles.porNumero(i + 1);
            if(misterio){
                g.setColor(new Color(0xC9BCA3));
                g.fillOval(cx - RADIO, cy - RADIO, RADIO * 2, RADIO * 2);
                g.setColor(Estilo.TEXTO);
                g.setFont(Estilo.TITULO);
                g.drawString("?", cx - 8, cy + 11);
                return;
            }
            if(r.getEstado() == EstadoNivel.DISPONIBLE){
                int extra = (int) (5 + 4 * Math.sin(fase));
                g.setColor(new Color(0xF2B705 + 0x55000000, true));
                g.fillOval(cx - RADIO - extra, cy - RADIO - extra, (RADIO + extra) * 2, (RADIO + extra) * 2);
            }
            g.setColor(r.getEstado().getColor());
            g.fillOval(cx - RADIO, cy - RADIO, RADIO * 2, RADIO * 2);
            g.setColor(nivel.getDificultad().getColor());
            g.setStroke(new BasicStroke(5f));
            g.drawOval(cx - RADIO, cy - RADIO, RADIO * 2, RADIO * 2);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 26));
            FontMetrics fm = g.getFontMetrics();
            String num = String.valueOf(i + 1);
            g.drawString(num, cx - fm.stringWidth(num) / 2, cy + 9);
            g.setFont(Estilo.NEGRITA);
            g.setColor(Estilo.TEXTO);
            String nombre = t(nivel.getClaveNombre());
            g.drawString(nombre, cx - g.getFontMetrics().stringWidth(nombre) / 2, cy + RADIO + 20);
            if(r.getEstado() == EstadoNivel.COMPLETADO){
                for(int e = 0; e < 3; e++){
                    g.setColor(e < r.getMejoresEstrellas() ? new Color(0xF2B705) : new Color(0xBDB29B));
                    g.fillOval(cx - 30 + e * 22, cy + RADIO + 28, 16, 16);
                }
                g.setColor(Estilo.TEXTO);
                String pts = String.valueOf(r.getMejorPuntaje());
                g.drawString(pts, cx - g.getFontMetrics().stringWidth(pts) / 2, cy + RADIO + 62);
            }
        }
    }
}
