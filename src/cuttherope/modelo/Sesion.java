package cuttherope.modelo;

import cuttherope.datos.DatosException;
import cuttherope.datos.RepositorioUsuarios;

public class Sesion {
    private final RepositorioUsuarios repo;
    private final Perfil perfil;
    private final Preferencias preferencias;
    private final Estadisticas estadisticas;
    private final Partida[] partidas;

    public Sesion(RepositorioUsuarios repo, Perfil perfil, Preferencias preferencias,
                  Estadisticas estadisticas, Partida[] partidas){
        this.repo = repo;
        this.perfil = perfil;
        this.preferencias = preferencias;
        this.estadisticas = estadisticas;
        this.partidas = partidas;
    }

    public Perfil getPerfil(){ return perfil; }
    public Preferencias getPreferencias(){ return preferencias; }
    public Estadisticas getEstadisticas(){ return estadisticas; }
    public Partida getPartida(int espacio){ return partidas[espacio - 1]; }

    public int primerEspacioLibre(){
        for(int i = 0; i < partidas.length; i++) if(partidas[i] == null) return i + 1;
        return 0;
    }

    public Partida crearPartida(int espacio) throws DatosException {
        Partida p = new Partida(espacio);
        partidas[espacio - 1] = p;
        repo.guardarPartida(perfil.getUsuario(), p);
        return p;
    }

    public void eliminarPartida(int espacio) throws DatosException {
        repo.eliminarPartida(perfil.getUsuario(), espacio);
        partidas[espacio - 1] = null;
    }

    public void guardarPerfil() throws DatosException { repo.guardarPerfil(perfil); }
    public void guardarPreferencias() throws DatosException { repo.guardarPreferencias(perfil.getUsuario(), preferencias); }
    public void guardarEstadisticas() throws DatosException { repo.guardarEstadisticas(perfil.getUsuario(), estadisticas); }
    public void guardarPartida(Partida p) throws DatosException {
        p.marcarGuardado();
        repo.guardarPartida(perfil.getUsuario(), p);
    }

    public void guardarTodo() throws DatosException {
        guardarPerfil();
        guardarPreferencias();
        guardarEstadisticas();
        for(Partida p : partidas) if(p != null) guardarPartida(p);
    }
}
