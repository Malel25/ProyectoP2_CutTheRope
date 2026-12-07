package cuttherope.modelo;

import cuttherope.audio.Pista;
import cuttherope.util.Idioma;
import java.io.Serializable;

public class Preferencias implements Serializable {
    private static final long serialVersionUID = 1L;

    private Idioma idioma = Idioma.ESPANOL;
    private Pista pistaMenu = Pista.MENU_ALEGRE;
    private Pista pistaMapa = Pista.MAPA_AVENTURA;
    private int volumenMusica = 60;
    private int volumenEfectos = 80;
    private boolean silencio;
    private boolean musicaActiva = true;
    private ModoCorte modoCorte = ModoCorte.ARRASTRE;

    public Idioma getIdioma(){ return idioma; }
    public Pista getPistaMenu(){ return pistaMenu; }
    public Pista getPistaMapa(){ return pistaMapa; }
    public int getVolumenMusica(){ return volumenMusica; }
    public int getVolumenEfectos(){ return volumenEfectos; }
    public boolean isSilencio(){ return silencio; }
    public boolean isMusicaActiva(){ return musicaActiva; }

    public ModoCorte getModoCorte(){ return modoCorte == null ? ModoCorte.ARRASTRE : modoCorte; }

    public void setIdioma(Idioma i){ idioma = i; }
    public void setPistaMenu(Pista p){ pistaMenu = p; }
    public void setPistaMapa(Pista p){ pistaMapa = p; }
    public void setVolumenMusica(int v){ volumenMusica = v; }
    public void setVolumenEfectos(int v){ volumenEfectos = v; }
    public void setSilencio(boolean s){ silencio = s; }
    public void setMusicaActiva(boolean m){ musicaActiva = m; }
    public void setModoCorte(ModoCorte m){ modoCorte = m; }
}
