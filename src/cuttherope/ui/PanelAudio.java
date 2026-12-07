package cuttherope.ui;

import cuttherope.Contexto;
import cuttherope.audio.EfectoSonido;
import cuttherope.audio.Pista;
import cuttherope.modelo.Preferencias;
import cuttherope.util.Estilo;
import cuttherope.util.Textos;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;

public class PanelAudio extends JPanel {
    private final Contexto ctx;
    private final Preferencias prefs;

    public PanelAudio(Contexto ctx, boolean conPistas){
        super(new GridBagLayout());
        this.ctx = ctx;
        this.prefs = ctx.getSesion().getPreferencias();
        setOpaque(false);
        int fila = 0;
        if(conPistas){
            fila = filaPista(fila, Textos.t("audio.pistamenu"), prefs.getPistaMenu(), true);
            fila = filaPista(fila, Textos.t("audio.pistamapa"), prefs.getPistaMapa(), false);
        }
        fila = filaSlider(fila, Textos.t("audio.musica"), prefs.getVolumenMusica(), true);
        fila = filaSlider(fila, Textos.t("audio.efectos"), prefs.getVolumenEfectos(), false);

        JCheckBox silencio = new JCheckBox(Textos.t("audio.silencio"), prefs.isSilencio());
        JCheckBox musica = new JCheckBox(Textos.t("audio.musicaactiva"), prefs.isMusicaActiva());
        for(JCheckBox c : new JCheckBox[]{silencio, musica}){ c.setOpaque(false); c.setFont(Estilo.NORMAL); }
        silencio.addActionListener(e -> { prefs.setSilencio(silencio.isSelected()); aplicarYGuardar(); });
        musica.addActionListener(e -> { prefs.setMusicaActiva(musica.isSelected()); aplicarYGuardar(); });
        add(silencio, celda(0, fila++, 3));
        add(musica, celda(0, fila++, 3));

        JButton probar = Estilo.boton(Textos.t("audio.probar"), e -> {
            ctx.getAudio().reproducir(EfectoSonido.CLIC);
            ctx.getAudio().reproducir(EfectoSonido.ACIERTO);
            ctx.getAudio().reproducir(EfectoSonido.FALLO);
            ctx.getAudio().reproducir(EfectoSonido.VICTORIA);
        });
        add(probar, celda(0, fila, 3));
    }

    private int filaPista(int fila, String texto, Pista actual, boolean esMenu){
        JComboBox<Pista> combo = new JComboBox<Pista>(Pista.seleccionables().toArray(new Pista[0]));
        combo.setSelectedItem(actual);
        combo.addActionListener(e -> {
            Pista p = (Pista) combo.getSelectedItem();
            if(esMenu) prefs.setPistaMenu(p); else prefs.setPistaMapa(p);
            aplicarYGuardar();
        });
        JButton escuchar = Estilo.boton(Textos.t("audio.escuchar"), e -> ctx.getAudio().cambiarPista((Pista) combo.getSelectedItem()));
        add(new JLabel(texto), celda(0, fila, 1));
        add(combo, celda(1, fila, 1));
        add(escuchar, celda(2, fila, 1));
        return fila + 1;
    }

    private int filaSlider(int fila, String texto, int valor, boolean esMusica){
        JSlider s = new JSlider(0, 100, valor);
        s.setOpaque(false);
        s.setMajorTickSpacing(25);
        s.setPaintTicks(true);
        s.addChangeListener(e -> {
            if(esMusica) prefs.setVolumenMusica(s.getValue()); else prefs.setVolumenEfectos(s.getValue());
            ctx.getAudio().aplicar(prefs);
            if(!s.getValueIsAdjusting()) guardar();
        });
        add(new JLabel(texto), celda(0, fila, 1));
        add(s, celda(1, fila, 2));
        return fila + 1;
    }

    private GridBagConstraints celda(int x, int y, int ancho){
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x; c.gridy = y; c.gridwidth = ancho;
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        return c;
    }

    private void aplicarYGuardar(){
        ctx.getAudio().aplicar(prefs);
        guardar();
    }

    private void guardar(){
        try{
            ctx.getSesion().guardarPreferencias();
        }catch(Exception e){
            ctx.getMensajes().agregar(Textos.t("err.escritura"));
        }
    }
}
