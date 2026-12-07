package cuttherope.ui;

import cuttherope.Contexto;
import cuttherope.audio.EfectoSonido;
import cuttherope.audio.Pista;
import cuttherope.datos.DatosException;
import cuttherope.datos.ResultadoLogin;
import cuttherope.util.Estilo;
import cuttherope.util.Idioma;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridBagLayout;

public class PantallaLogin extends Pantalla {
    public PantallaLogin(Contexto ctx){ super(ctx); }

    @Override
    protected void construir(){
        musica(Pista.MENU_ALEGRE);
        contenido.setLayout(new GridBagLayout());
        JPanel tarjeta = Estilo.tarjeta();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));

        tarjeta.add(centrar(Estilo.titulo("Cut the Rope")));
        tarjeta.add(centrar(Estilo.etiqueta(t("login.titulo"))));
        tarjeta.add(espacio(14));

        JTextField usuario = new JTextField();
        JPasswordField clave = new JPasswordField();
        Estilo.campo(usuario);
        Estilo.campo(clave);
        tarjeta.add(centrar(Estilo.etiqueta(t("campo.usuario"))));
        tarjeta.add(centrar(usuario));
        tarjeta.add(espacio(8));
        tarjeta.add(centrar(Estilo.etiqueta(t("campo.clave"))));
        tarjeta.add(centrar(clave));

        JCheckBox ver = new JCheckBox(t("campo.ver"));
        ver.setOpaque(false);
        char oculto = clave.getEchoChar();
        ver.addActionListener(e -> clave.setEchoChar(ver.isSelected() ? (char) 0 : oculto));
        tarjeta.add(centrar(ver));

        JLabel error = Estilo.mensaje(true);
        tarjeta.add(centrar(error));

        Runnable ingresar = () -> {
            String u = usuario.getText().trim();
            ResultadoLogin r = ctx.getRepositorio().validar(u, new String(clave.getPassword()));
            if(!r.permiteEntrar()){
                error.setText(t(r.getClaveTexto()));
                ctx.getAudio().reproducir(EfectoSonido.FALLO);
                return;
            }
            try{
                ctx.abrirSesion(ctx.getRepositorio().abrirSesion(u));
                ctx.getNavegador().reemplazarTodo(new PantallaMenu(ctx));
            }catch(DatosException ex){
                error.setText(t(ex.getCausa().getClaveTexto()));
            }
        };
        usuario.addActionListener(e -> ingresar.run());
        clave.addActionListener(e -> ingresar.run());

        tarjeta.add(centrar(boton(t("login.ingresar"), ingresar)));
        tarjeta.add(espacio(8));
        tarjeta.add(centrar(boton(t("login.crear"), () -> ctx.getNavegador().ir(new PantallaRegistro(ctx)))));
        tarjeta.add(espacio(8));
        tarjeta.add(centrar(boton(t("login.salir"), () -> ctx.salir())));
        tarjeta.add(espacio(10));

        JComboBox<Idioma> idioma = new JComboBox<Idioma>(Idioma.values());
        idioma.setSelectedItem(cuttherope.util.Textos.getIdioma());
        idioma.addActionListener(e -> {
            cuttherope.util.Textos.setIdioma((Idioma) idioma.getSelectedItem());
            ctx.getNavegador().refrescar();
        });
        tarjeta.add(centrar(idioma));
        contenido.add(tarjeta);
    }
}
