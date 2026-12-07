package cuttherope.ui;

import cuttherope.Contexto;
import cuttherope.modelo.EntradaRanking;
import cuttherope.modelo.Estadisticas;
import cuttherope.modelo.RegistroHistorial;
import cuttherope.datos.DatosException;
import cuttherope.util.Estilo;
import cuttherope.util.Formato;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class PantallaEstadisticas extends Pantalla {
    public PantallaEstadisticas(Contexto ctx){ super(ctx); }

    @Override
    protected void construir(){
        musica(ctx.getSesion().getPreferencias().getPistaMenu());
        Estadisticas e = ctx.getSesion().getEstadisticas();
        contenido.setLayout(new BorderLayout(10, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 24, 0, 24));
        contenido.add(Estilo.titulo(t("stats.titulo")), BorderLayout.NORTH);

        JPanel resumen = Estilo.tarjeta();
        resumen.setLayout(new GridLayout(0, 1, 0, 4));
        resumen.add(Estilo.etiqueta(t("stats.partidas", e.getIntentosJugados())));
        resumen.add(Estilo.etiqueta(t("stats.completados", e.getNivelesCompletados())));
        resumen.add(Estilo.etiqueta(t("stats.promedio", Formato.tiempo(e.getTiempoPromedioNivel()))));
        resumen.add(Estilo.etiqueta(t("stats.total", Formato.tiempo(e.getTiempoTotal()))));
        resumen.add(Estilo.etiqueta(t("stats.puntaje", e.getPuntajeGeneral())));

        DefaultTableModel historial = tabla(t("h.fecha"), t("h.nivel"), t("h.resultado"), t("h.estrellas"), t("h.puntaje"), t("h.tiempo"));
        List<RegistroHistorial> lista = e.getHistorial();
        for(int i = lista.size() - 1; i >= 0; i--){
            RegistroHistorial r = lista.get(i);
            historial.addRow(new Object[]{Formato.fecha(r.getFecha()), r.getNivel(),
                    r.isVictoria() ? t("h.victoria") : t("h.derrota"), r.getEstrellas(), r.getPuntaje(), Formato.tiempo(r.getSegundos())});
        }
        DefaultTableModel ranking = tabla("#", t("r.usuario"), t("r.nombre"), t("r.puntaje"), t("r.niveles"));
        int pos = 1;
        for(EntradaRanking r : ctx.getRepositorio().ranking(10)){
            ranking.addRow(new Object[]{pos++, r.getUsuario(), r.getNombreCompleto(), r.getPuntaje(), r.getNiveles()});
        }

        JPanel centro = new JPanel(new GridLayout(1, 2, 14, 0));
        centro.setOpaque(false);
        centro.add(conTitulo(t("stats.historial"), historial));
        centro.add(conTitulo(t("stats.ranking"), ranking));

        JPanel medio = new JPanel(new BorderLayout(0, 10));
        medio.setOpaque(false);
        medio.add(resumen, BorderLayout.NORTH);
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilo.NEGRITA);
        pestanas.addTab(t("stats.pestanahist"), centro);
        pestanas.addTab(t("stats.pestanacomp"), panelComparar(e));
        medio.add(pestanas, BorderLayout.CENTER);
        contenido.add(medio, BorderLayout.CENTER);
        JPanel abajo = new JPanel();
        abajo.setOpaque(false);
        abajo.add(boton(t("volver"), () -> ctx.getNavegador().regresar()));
        contenido.add(abajo, BorderLayout.SOUTH);
    }

    private JPanel panelComparar(Estadisticas yo){
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        String miUsuario = ctx.getSesion().getPerfil().getUsuario();
        JComboBox<String> rivales = new JComboBox<String>();
        for(EntradaRanking r : ctx.getRepositorio().ranking(1000)){
            if(!r.getUsuario().equals(miUsuario)) rivales.addItem(r.getUsuario());
        }
        if(rivales.getItemCount() == 0){
            p.add(Estilo.etiqueta(t("cmp.nadie")), BorderLayout.NORTH);
            return p;
        }
        DefaultTableModel modelo = tabla(t("cmp.dato"), miUsuario, "");
        JTable tabla = new JTable(modelo);
        Runnable llenar = () -> {
            String rival = (String) rivales.getSelectedItem();
            try{
                Estadisticas otro = ctx.getRepositorio().leerEstadisticas(rival);
                modelo.setColumnIdentifiers(new Object[]{t("cmp.dato"), miUsuario, rival});
                modelo.setRowCount(0);
                modelo.addRow(new Object[]{t("cmp.partidas"), yo.getIntentosJugados(), otro.getIntentosJugados()});
                modelo.addRow(new Object[]{t("cmp.completados"), yo.getNivelesCompletados(), otro.getNivelesCompletados()});
                modelo.addRow(new Object[]{t("cmp.promedio"), Formato.tiempo(yo.getTiempoPromedioNivel()), Formato.tiempo(otro.getTiempoPromedioNivel())});
                modelo.addRow(new Object[]{t("cmp.total"), Formato.tiempo(yo.getTiempoTotal()), Formato.tiempo(otro.getTiempoTotal())});
                modelo.addRow(new Object[]{t("cmp.puntaje"), yo.getPuntajeGeneral(), otro.getPuntajeGeneral()});
            }catch(DatosException ex){
                ctx.getMensajes().agregar(t("cmp.error"));
            }
        };
        rivales.addActionListener(ev -> llenar.run());
        llenar.run();
        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.setOpaque(false);
        arriba.add(Estilo.etiqueta(t("cmp.rival")));
        arriba.add(rivales);
        p.add(arriba, BorderLayout.NORTH);
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return p;
    }

    private DefaultTableModel tabla(String... columnas){
        return new DefaultTableModel(columnas, 0){
            @Override public boolean isCellEditable(int f, int c){ return false; }
        };
    }

    private JPanel conTitulo(String titulo, DefaultTableModel modelo){
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(titulo);
        l.setFont(Estilo.SUBTITULO);
        p.add(l, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
        return p;
    }
}
