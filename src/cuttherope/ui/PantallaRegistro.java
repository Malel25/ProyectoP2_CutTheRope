package cuttherope.ui;

import cuttherope.Contexto;
import cuttherope.audio.EfectoSonido;
import cuttherope.datos.DatosException;
import cuttherope.datos.RepositorioUsuarios;
import cuttherope.datos.ReglaClave;
import cuttherope.util.Estilo;
import java.awt.GridBagLayout;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class PantallaRegistro extends Pantalla {
    public PantallaRegistro(Contexto ctx){ super(ctx); }

    @Override
    protected void construir(){
        contenido.setLayout(new GridBagLayout());
        JPanel tarjeta = Estilo.tarjeta();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.add(centrar(Estilo.titulo(t("reg.titulo"))));
        tarjeta.add(espacio(10));

        JTextField usuario = new JTextField(), nombre = new JTextField();
        JPasswordField clave = new JPasswordField(), confirmar = new JPasswordField();
        for(JTextField c : new JTextField[]{usuario, nombre, clave, confirmar}) Estilo.campo(c);
        tarjeta.add(centrar(Estilo.etiqueta(t("reg.usuario"))));
        tarjeta.add(centrar(usuario));
        tarjeta.add(centrar(Estilo.etiqueta(t("reg.nombre"))));
        tarjeta.add(centrar(nombre));
        tarjeta.add(centrar(Estilo.etiqueta(t("campo.clave"))));
        tarjeta.add(centrar(clave));
        tarjeta.add(centrar(Estilo.etiqueta(t("reg.confirmar"))));
        tarjeta.add(centrar(confirmar));

        JCheckBox ver = new JCheckBox(t("campo.ver"));
        ver.setOpaque(false);
        char oculto = clave.getEchoChar();
        ver.addActionListener(e -> {
            char c = ver.isSelected() ? (char) 0 : oculto;
            clave.setEchoChar(c);
            confirmar.setEchoChar(c);
        });
        tarjeta.add(centrar(ver));

        Map<ReglaClave, JLabel> marcas = new EnumMap<ReglaClave, JLabel>(ReglaClave.class);
        for(ReglaClave r : ReglaClave.values()){
            JLabel l = Estilo.etiqueta("");
            marcas.put(r, l);
            tarjeta.add(centrar(l));
        }
        Runnable refrescarReglas = () -> {
            String c = new String(clave.getPassword());
            for(ReglaClave r : ReglaClave.values()){
                boolean ok = r.cumple(c);
                JLabel l = marcas.get(r);
                l.setText((ok ? "[x] " : "[ ] ") + t(r.getClaveTexto()));
                l.setForeground(ok ? Estilo.OK : Estilo.ERROR);
            }
        };
        refrescarReglas.run();
        clave.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){ refrescarReglas.run(); }
            public void removeUpdate(DocumentEvent e){ refrescarReglas.run(); }
            public void changedUpdate(DocumentEvent e){ refrescarReglas.run(); }
        });

        JLabel error = Estilo.mensaje(true);
        tarjeta.add(centrar(error));
        tarjeta.add(centrar(boton(t("reg.crear"), () -> {
            String u = usuario.getText().trim(), n = nombre.getText().trim();
            String c = new String(clave.getPassword()), c2 = new String(confirmar.getPassword());
            String problema = validar(u, n, c, c2);
            if(problema != null){
                error.setText(problema);
                ctx.getAudio().reproducir(EfectoSonido.FALLO);
                return;
            }
            try{
                ctx.getRepositorio().registrar(u, n, c);
                ctx.getAudio().reproducir(EfectoSonido.VICTORIA);
                JOptionPane.showMessageDialog(this, t("reg.exito"));
                ctx.getNavegador().regresar();
            }catch(DatosException ex){
                error.setText(t(ex.getCausa().getClaveTexto()));
            }
        })));
        tarjeta.add(espacio(8));
        tarjeta.add(centrar(boton(t("volver"), () -> ctx.getNavegador().regresar())));
        contenido.add(tarjeta);
    }

    private String validar(String usuario, String nombre, String clave, String confirmacion){
        if(usuario.isEmpty() || nombre.isEmpty() || clave.isEmpty() || confirmacion.isEmpty()) return t("login.vacios");
        if(!RepositorioUsuarios.usuarioValido(usuario)) return t("reg.usuarioinvalido");
        if(ctx.getRepositorio().existe(usuario)) return t("reg.usuarioexiste");
        if(!ReglaClave.todasCumplen(clave)) return t("reg.clavedebil");
        if(!clave.equals(confirmacion)) return t("reg.noigual");
        return null;
    }
}
