package cuttherope;

import cuttherope.datos.GestorArchivos;
import cuttherope.datos.RepositorioUsuarios;
import cuttherope.hilos.HiloAudio;
import cuttherope.juego.ColaMensajes;
import cuttherope.modelo.Sesion;
import cuttherope.ui.Navegador;
import cuttherope.util.Textos;

public class Contexto {
    private final GestorArchivos archivos = new GestorArchivos("datos");
    private final RepositorioUsuarios repositorio = new RepositorioUsuarios(archivos);
    private final HiloAudio audio = new HiloAudio();
    private final ColaMensajes mensajes = new ColaMensajes();
    private Navegador navegador;
    private Sesion sesion;

    public GestorArchivos getArchivos(){ return archivos; }
    public RepositorioUsuarios getRepositorio(){ return repositorio; }
    public HiloAudio getAudio(){ return audio; }
    public ColaMensajes getMensajes(){ return mensajes; }
    public Navegador getNavegador(){ return navegador; }
    public Sesion getSesion(){ return sesion; }

    public void setNavegador(Navegador n){ navegador = n; }

    public void iniciarAudio(){ audio.start(); }

    public void abrirSesion(Sesion s){
        sesion = s;
        Textos.setIdioma(s.getPreferencias().getIdioma());
        audio.aplicar(s.getPreferencias());
    }

    public void cerrarSesion(){
        if(sesion != null){
            try{ sesion.guardarTodo(); }catch(Exception e){ mensajes.agregar(Textos.t("err.escritura")); }
        }
        sesion = null;
    }

    public void descartarSesion(){ sesion = null; }

    public void salir(){
        if(navegador != null) navegador.liberarTodas();
        cerrarSesion();
        audio.detener();
        System.exit(0);
    }
}
