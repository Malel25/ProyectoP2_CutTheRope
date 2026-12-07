package cuttherope.ui;

import cuttherope.Contexto;
import cuttherope.modelo.Sesion;
import cuttherope.util.Estilo;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PantallaMenu extends Pantalla {
    public PantallaMenu(Contexto ctx){ super(ctx); }

    @Override
    protected void construir(){
        Sesion s = ctx.getSesion();
        musica(s.getPreferencias().getPistaMenu());
        contenido.setLayout(new GridBagLayout());
        JPanel tarjeta = Estilo.tarjeta();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));

        JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        cabecera.setOpaque(false);
        AvatarVista foto = new AvatarVista(s.getPerfil().getAvatar(), 90);
        foto.setImagen(s.getPerfil().getImagen());
        cabecera.add(foto);
        JLabel hola = new JLabel(t("menu.hola", s.getPerfil().getNombreCompleto()));
        hola.setFont(Estilo.SUBTITULO);
        hola.setForeground(Estilo.TEXTO);
        cabecera.add(hola);
        tarjeta.add(centrar(cabecera));
        tarjeta.add(espacio(14));

        tarjeta.add(centrar(boton(t("menu.jugar"), () -> ctx.getNavegador().ir(new PantallaJugar(ctx)))));
        tarjeta.add(espacio(8));
        tarjeta.add(centrar(boton(t("menu.config"), () -> ctx.getNavegador().ir(new PantallaConfig(ctx)))));
        tarjeta.add(espacio(8));
        tarjeta.add(centrar(boton(t("menu.stats"), () -> ctx.getNavegador().ir(new PantallaEstadisticas(ctx)))));
        tarjeta.add(espacio(8));
        tarjeta.add(centrar(boton(t("menu.cerrar"), () -> {
            ctx.cerrarSesion();
            ctx.getNavegador().reemplazarTodo(new PantallaLogin(ctx));
        })));
        tarjeta.add(espacio(8));
        tarjeta.add(centrar(boton(t("menu.salir"), () -> ctx.salir())));
        contenido.add(tarjeta);
    }
}
