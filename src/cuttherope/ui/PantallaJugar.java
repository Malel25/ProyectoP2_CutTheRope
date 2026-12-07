package cuttherope.ui;

import cuttherope.Contexto;
import cuttherope.datos.DatosException;
import cuttherope.modelo.Partida;
import cuttherope.modelo.Sesion;
import cuttherope.util.Estilo;
import cuttherope.util.Formato;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class PantallaJugar extends Pantalla {
    private static final int SOLO_VER = 0, CONTINUAR = 1, ELIMINAR = 2;
    private int modo = SOLO_VER;

    public PantallaJugar(Contexto ctx){ super(ctx); }

    @Override
    protected void construir(){
        Sesion s = ctx.getSesion();
        musica(s.getPreferencias().getPistaMenu());
        contenido.setLayout(new java.awt.BorderLayout());
        JPanel centro = columna();
        centro.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 40, 10, 40));
        centro.add(centrar(Estilo.titulo(t("jugar.titulo"))));
        centro.add(espacio(14));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        acciones.setOpaque(false);
        acciones.add(boton(t("jugar.nueva"), this::nuevaPartida));
        acciones.add(boton(t("jugar.continuar"), () -> { modo = CONTINUAR; mostrar(); }));
        acciones.add(boton(t("jugar.eliminar"), () -> { modo = ELIMINAR; mostrar(); }));
        centro.add(centrar(acciones));
        centro.add(espacio(16));

        JPanel lista = new JPanel(new GridLayout(1, Partida.MAX_PARTIDAS, 14, 0));
        lista.setOpaque(false);
        for(int espacio = 1; espacio <= Partida.MAX_PARTIDAS; espacio++) lista.add(tarjetaPartida(espacio));
        centro.add(lista);
        centro.add(espacio(14));
        centro.add(centrar(boton(t("volver"), () -> ctx.getNavegador().regresar())));
        contenido.add(centro, java.awt.BorderLayout.CENTER);
    }

    private JPanel tarjetaPartida(int espacio){
        Partida p = ctx.getSesion().getPartida(espacio);
        JPanel t = Estilo.tarjeta();
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(centrar(new JLabel(t("jugar.espacio", espacio))));
        t.add(espacio(8));
        if(p == null){
            t.add(centrar(Estilo.etiqueta(t("jugar.libre"))));
            return t;
        }
        t.add(centrar(Estilo.etiqueta(t("jugar.fecha", Formato.fecha(p.getUltimoGuardado())))));
        t.add(centrar(Estilo.etiqueta(t("jugar.nivel", p.getNivelAlcanzado()))));
        t.add(centrar(Estilo.etiqueta(t("jugar.puntaje", p.getPuntaje()))));
        t.add(centrar(Estilo.etiqueta(t("jugar.tiempo", Formato.tiempo(p.getTiempoJugado())))));
        t.add(espacio(8));
        if(modo == CONTINUAR) t.add(centrar(boton(t("jugar.abrir"), () -> abrir(p))));
        if(modo == ELIMINAR) t.add(centrar(boton(t("jugar.borrar"), () -> eliminar(espacio))));
        return t;
    }

    private void nuevaPartida(){
        int libre = ctx.getSesion().primerEspacioLibre();
        if(libre == 0){
            int r = JOptionPane.showConfirmDialog(this, t("jugar.lleno"), t("jugar.titulo"), JOptionPane.YES_NO_OPTION);
            if(r == JOptionPane.YES_OPTION){ modo = ELIMINAR; mostrar(); }
            return;
        }
        try{
            abrir(ctx.getSesion().crearPartida(libre));
        }catch(DatosException e){
            ctx.getMensajes().agregar(t(e.getCausa().getClaveTexto()));
        }
    }

    private void abrir(Partida p){ ctx.getNavegador().ir(new PantallaMapa(ctx, p)); }

    private void eliminar(int espacio){
        int r = JOptionPane.showConfirmDialog(this, t("jugar.confirmar", espacio), t("jugar.eliminar"), JOptionPane.YES_NO_OPTION);
        if(r != JOptionPane.YES_OPTION) return;
        try{
            ctx.getSesion().eliminarPartida(espacio);
            ctx.getMensajes().agregar(t("jugar.eliminada"));
        }catch(DatosException e){
            ctx.getMensajes().agregar(t(e.getCausa().getClaveTexto()));
        }
        mostrar();
    }
}
