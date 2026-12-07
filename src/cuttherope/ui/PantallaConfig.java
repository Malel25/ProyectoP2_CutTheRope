package cuttherope.ui;

import java.awt.Dimension;
import javax.swing.JCheckBox;
import cuttherope.Contexto;
import cuttherope.datos.ReglaClave;
import cuttherope.modelo.Avatar;
import cuttherope.modelo.ModoCorte;
import cuttherope.modelo.Perfil;
import cuttherope.modelo.Preferencias;
import cuttherope.util.Estilo;
import cuttherope.util.Formato;
import cuttherope.util.Idioma;
import cuttherope.util.Textos;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

public class PantallaConfig extends Pantalla {
    private int pestanaActual;

    public PantallaConfig(Contexto ctx){ super(ctx); }

    @Override
    protected void construir(){
        musica(ctx.getSesion().getPreferencias().getPistaMenu());
        contenido.setLayout(new BorderLayout(0, 10));
        contenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 40, 0, 40));
        contenido.add(Estilo.titulo(t("cfg.titulo")), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilo.NEGRITA);
        pestanas.addTab(t("cfg.datos"), pestanaDatos());
        pestanas.addTab(t("cfg.imagenes"), pestanaAvatar());
        pestanas.addTab(t("cfg.audio"), envolver(new PanelAudio(ctx, true)));
        pestanas.addTab(t("cfg.controles"), pestanaControles());
        pestanas.addTab(t("cfg.idioma"), pestanaIdioma());
        pestanas.setSelectedIndex(pestanaActual);
        pestanas.addChangeListener(e -> pestanaActual = pestanas.getSelectedIndex());
        contenido.add(pestanas, BorderLayout.CENTER);

        JPanel abajo = new JPanel();
        abajo.setOpaque(false);
        abajo.add(boton(t("volver"), () -> ctx.getNavegador().regresar()));
        contenido.add(abajo, BorderLayout.SOUTH);
    }

    private JPanel envolver(JPanel interior){
        JPanel p = Estilo.tarjeta();
        p.setLayout(new FlowLayout(FlowLayout.CENTER));
        p.add(interior);
        return p;
    }

    private JPanel pestanaDatos(){
        Perfil perfil = ctx.getSesion().getPerfil();
        JPanel p = Estilo.tarjeta();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Estilo.etiqueta(t("cfg.usuario", perfil.getUsuario())));
        p.add(Estilo.etiqueta(t("cfg.registro", Formato.fecha(perfil.getFechaRegistro()))));
        p.add(Estilo.etiqueta(t("cfg.ultima", Formato.fecha(perfil.getSesionAnterior()))));
        p.add(espacio(10));

        JTextField nombre = new JTextField(perfil.getNombreCompleto(), 20);
        Estilo.campo(nombre);
        JPanel filaNombre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaNombre.setOpaque(false);
        filaNombre.add(Estilo.etiqueta(t("reg.nombre")));
        filaNombre.add(nombre);
        filaNombre.add(boton(t("cfg.guardar"), () -> {
            if(nombre.getText().trim().isEmpty()){ ctx.getMensajes().agregar(t("login.vacios")); return; }
            perfil.setNombreCompleto(nombre.getText().trim());
            guardarPerfil();
            ctx.getMensajes().agregar(t("cfg.guardado"));
        }));
        p.add(filaNombre);
        p.add(espacio(6));

        JPasswordField actual = new JPasswordField(), nueva = new JPasswordField(), repetir = new JPasswordField();
        final JPasswordField[] claves = {actual, nueva, repetir};
        final String[] titulos = {t("cfg.claveactual"), t("cfg.clavenueva"), t("reg.confirmar")};
        JPanel filaClave = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filaClave.setOpaque(false);
        for(int i = 0; i < claves.length; i++){
            claves[i].setFont(Estilo.NORMAL);
            claves[i].setPreferredSize(new Dimension(170, 30));
            claves[i].setMaximumSize(new Dimension(170, 30));
            claves[i].setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            JPanel columna = new JPanel();
            columna.setOpaque(false);
            columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
            JLabel titulo = Estilo.etiqueta(titulos[i]);
            titulo.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            columna.add(titulo);
            columna.add(claves[i]);
            filaClave.add(columna);
        }
        p.add(filaClave);
        final char oculto = actual.getEchoChar();
        JCheckBox ver = new JCheckBox(t("campo.ver"));
        ver.setOpaque(false);
        ver.setFont(Estilo.NORMAL);
        ver.addActionListener(e -> {
            for(JPasswordField f : claves) f.setEchoChar(ver.isSelected() ? (char) 0 : oculto);
        });
        JPanel filaVer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaVer.setOpaque(false);
        filaVer.add(ver);
        p.add(filaVer);
        
        JLabel error = Estilo.mensaje(true);
        p.add(error);
        p.add(boton(t("cfg.cambiarclave"), () -> {
            String n = new String(nueva.getPassword());
            if(!perfil.claveCorrecta(new String(actual.getPassword()))){ error.setText(t("cfg.claveactualmal")); return; }
            for(ReglaClave r : ReglaClave.values()){
                if(!r.cumple(n)){ error.setText(t(r.getClaveTexto())); return; }
            }
            if(!n.equals(new String(repetir.getPassword()))){ error.setText(t("reg.noigual")); return; }
            perfil.cambiarClave(n);
            guardarPerfil();
            error.setText(" ");
            actual.setText(""); nueva.setText(""); repetir.setText("");
            ctx.getMensajes().agregar(t("cfg.clavecambiada"));
        }));
        p.add(espacio(10));
        p.add(boton(t("cfg.eliminarcuenta"), this::eliminarCuenta));
        
        for(java.awt.Component c : p.getComponents()){
            if(!(c instanceof javax.swing.JComponent)) continue;
            javax.swing.JComponent jc = (javax.swing.JComponent) c;
            jc.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            if(c instanceof javax.swing.JButton) jc.setMaximumSize(jc.getPreferredSize());
            else if(!(c instanceof javax.swing.Box.Filler)) jc.setMaximumSize(new Dimension(Integer.MAX_VALUE, jc.getPreferredSize().height));
        }
        
        return p;
    }

    private void eliminarCuenta(){
        String usuario = ctx.getSesion().getPerfil().getUsuario();
        if(JOptionPane.showConfirmDialog(this, t("cfg.elim1"), t("cfg.eliminarcuenta"), JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        String escrito = JOptionPane.showInputDialog(this, t("cfg.elim2", usuario));
        if(escrito == null || !escrito.equals(usuario)) return;
        ctx.descartarSesion();
        ctx.getRepositorio().eliminarUsuario(usuario);
        ctx.getNavegador().reemplazarTodo(new PantallaLogin(ctx));
    }

    private void guardarPerfil(){
        try{ ctx.getSesion().guardarPerfil(); }
        catch(Exception e){ ctx.getMensajes().agregar(t("err.escritura")); }
    }

    private JPanel pestanaAvatar(){
        Perfil perfil = ctx.getSesion().getPerfil();
        JPanel p = Estilo.tarjeta();
        p.setLayout(new BorderLayout(20, 0));
        AvatarVista vista = new AvatarVista(perfil.getAvatar(), 190);
        vista.setImagen(perfil.getImagen());
        JLabel nombre = new JLabel(perfil.tieneImagenPropia() ? t("cfg.imagenpropia") : perfil.getAvatar().getNombre(), JLabel.CENTER);
        nombre.setFont(Estilo.SUBTITULO);
        JPanel previa = columna();
        previa.add(centrar(vista));
        previa.add(centrar(nombre));
        previa.add(espacio(10));

        JPanel galeria = new JPanel(new GridLayout(2, 4, 8, 8));
        galeria.setOpaque(false);
        final Avatar[] elegido = {perfil.getAvatar()};
        final byte[][] propia = {perfil.getImagenPropia()};
        final AvatarVista[] celdas = new AvatarVista[Avatar.values().length];
        for(Avatar a : Avatar.values()){
            AvatarVista celda = new AvatarVista(a, 96);
            celdas[a.ordinal()] = celda;
            celda.setResaltado(propia[0] == null && a == elegido[0]);
            celda.addMouseListener(new MouseAdapter(){
                @Override public void mouseClicked(MouseEvent e){
                    elegido[0] = a;
                    propia[0] = null;
                    for(AvatarVista c : celdas) c.setResaltado(c.getAvatar() == a);
                    vista.setImagen(null);
                    vista.setAvatar(a);
                    nombre.setText(a.getNombre());
                }
            });
            galeria.add(celda);
        }

        JButton cargar = boton(t("cfg.cargar"), () -> {
            JFileChooser selector = new JFileChooser();
            selector.setFileFilter(new FileNameExtensionFilter("PNG / JPG", "png", "jpg", "jpeg"));
            if(selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
            try{
                byte[] png = reducirImagen(selector.getSelectedFile());
                propia[0] = png;
                vista.setImagen(ImageIO.read(new ByteArrayInputStream(png)));
                nombre.setText(t("cfg.imagenpropia"));
                for(AvatarVista c : celdas) c.setResaltado(false);
            }catch(IOException ex){
                ctx.getMensajes().agregar(t("cfg.imagenerror"));
            }
        });
        previa.add(centrar(cargar));
        previa.add(espacio(6));
        previa.add(centrar(boton(t("cfg.confirmar"), () -> {
            if(propia[0] != null) perfil.setImagenPropia(propia[0]);
            else perfil.setAvatar(elegido[0]);
            guardarPerfil();
            ctx.getMensajes().agregar(t("cfg.avatarok"));
        })));
        p.add(previa, BorderLayout.WEST);
        p.add(galeria, BorderLayout.CENTER);
        return p;
    }

    private byte[] reducirImagen(File archivo) throws IOException {
        BufferedImage origen = ImageIO.read(archivo);
        if(origen == null) throw new IOException("no es una imagen");
        int lado = Math.min(origen.getWidth(), origen.getHeight());
        BufferedImage cuadrada = origen.getSubimage((origen.getWidth() - lado) / 2, (origen.getHeight() - lado) / 2, lado, lado);
        BufferedImage chica = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = chica.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(cuadrada, 0, 0, 128, 128, null);
        g.dispose();
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        ImageIO.write(chica, "png", salida);
        return salida.toByteArray();
    }

    private JPanel pestanaControles(){
        Preferencias prefs = ctx.getSesion().getPreferencias();
        JPanel p = Estilo.tarjeta();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JComboBox<ModoCorte> combo = new JComboBox<ModoCorte>(ModoCorte.values());
        combo.setSelectedItem(prefs.getModoCorte());
        combo.setMaximumSize(new java.awt.Dimension(280, 30));
        combo.addActionListener(e -> {
            prefs.setModoCorte((ModoCorte) combo.getSelectedItem());
            try{ ctx.getSesion().guardarPreferencias(); }catch(Exception ex){ ctx.getMensajes().agregar(t("err.escritura")); }
            ctx.getMensajes().agregar(t("cfg.guardado"));
        });
        p.add(Estilo.etiqueta(t("ctl.modo")));
        p.add(espacio(6));
        p.add(combo);
        p.add(espacio(14));
        p.add(Estilo.etiqueta(t("ctl.ayuda1")));
        p.add(Estilo.etiqueta(t("ctl.ayuda2")));
        p.add(Estilo.etiqueta(t("ctl.ayuda3")));
        return p;
    }

    private JPanel pestanaIdioma(){
        Preferencias prefs = ctx.getSesion().getPreferencias();
        JPanel p = Estilo.tarjeta();
        p.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 20));
        JComboBox<Idioma> combo = new JComboBox<Idioma>(Idioma.values());
        combo.setSelectedItem(prefs.getIdioma());
        combo.addActionListener(e -> {
            Idioma nuevo = (Idioma) combo.getSelectedItem();
            prefs.setIdioma(nuevo);
            Textos.setIdioma(nuevo);
            try{ ctx.getSesion().guardarPreferencias(); }catch(Exception ex){ ctx.getMensajes().agregar(t("err.escritura")); }
            ctx.getNavegador().refrescar();
        });
        p.add(Estilo.etiqueta(t("cfg.elegiridioma")));
        p.add(combo);
        return p;
    }
}
