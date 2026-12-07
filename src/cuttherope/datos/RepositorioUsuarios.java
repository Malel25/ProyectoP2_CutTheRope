package cuttherope.datos;

import cuttherope.modelo.EntradaRanking;
import cuttherope.modelo.Estadisticas;
import cuttherope.modelo.Partida;
import cuttherope.modelo.Perfil;
import cuttherope.modelo.Preferencias;
import cuttherope.modelo.Sesion;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public class RepositorioUsuarios {
    private static final Pattern USUARIO_VALIDO = Pattern.compile("[A-Za-z0-9_]{3,20}");

    private final GestorArchivos archivos;
    private final List<String> avisos = Collections.synchronizedList(new ArrayList<String>());

    public RepositorioUsuarios(GestorArchivos archivos){ this.archivos = archivos; }

    public static boolean usuarioValido(String usuario){ return USUARIO_VALIDO.matcher(usuario).matches(); }

    public List<String> tomarAvisos(){
        synchronized(avisos){
            List<String> copia = new ArrayList<String>(avisos);
            avisos.clear();
            return copia;
        }
    }

    public void verificarArchivos(){
        File[] carpetas = archivos.carpetaUsuarios().listFiles();
        if(carpetas == null) return;
        for(File carpeta : carpetas){
            String u = carpeta.getName();
            if(!carpeta.isDirectory() || !usuarioValido(u)) continue;
            try{
                archivos.crearCarpetasUsuario(u);
                archivos.leer(archivos.archivo(u, "perfil.dat"), Perfil.class);
                cargarORestaurar(archivos.archivo(u, "preferencias.dat"), Preferencias.class, new Preferencias());
                cargarORestaurar(archivos.archivo(u, "estadisticas.dat"), Estadisticas.class, new Estadisticas());
            }catch(DatosException e){
                File f = e.getArchivo();
                boolean esPerfil = f != null && f.getName().startsWith("perfil.dat");
                if(esPerfil) avisos.add(e.getCausa() == DatosException.Causa.FALTANTE ? "err.sinperfil" : "err.perfildanado");
                else avisos.add(e.getCausa().getClaveTexto());
                continue;
            }
            for(int i = 1; i <= Partida.MAX_PARTIDAS; i++){
                File partida = archivos.archivoPartida(u, i);
                if(!partida.isFile()) continue;
                try{
                    archivos.leer(partida, Partida.class);
                }catch(DatosException e){
                    avisos.add("err.partida");
                }
            }
        }
    }

    public Estadisticas leerEstadisticas(String usuario) throws DatosException {
        return archivos.leer(archivos.archivo(usuario, "estadisticas.dat"), Estadisticas.class);
    }

    public boolean existe(String usuario){
        return usuarioValido(usuario) && archivos.carpetaUsuario(usuario).isDirectory();
    }

    public synchronized void registrar(String usuario, String nombreCompleto, String clave) throws DatosException {
        archivos.crearCarpetasUsuario(usuario);
        archivos.guardar(archivos.archivo(usuario, "perfil.dat"), new Perfil(usuario, nombreCompleto, clave));
        archivos.guardar(archivos.archivo(usuario, "preferencias.dat"), new Preferencias());
        archivos.guardar(archivos.archivo(usuario, "estadisticas.dat"), new Estadisticas());
    }

    public ResultadoLogin validar(String usuario, String clave){
        if(usuario.isEmpty() || clave.isEmpty()) return ResultadoLogin.CAMPOS_VACIOS;
        if(!existe(usuario)) return ResultadoLogin.USUARIO_INEXISTENTE;
        try{
            Perfil perfil = archivos.leer(archivos.archivo(usuario, "perfil.dat"), Perfil.class);
            return perfil.claveCorrecta(clave) ? ResultadoLogin.OK : ResultadoLogin.CLAVE_INCORRECTA;
        }catch(DatosException e){
            return e.getCausa() == DatosException.Causa.FALTANTE ? ResultadoLogin.USUARIO_INEXISTENTE : ResultadoLogin.ARCHIVO_DANADO;
        }
    }

    public Sesion abrirSesion(String usuario) throws DatosException {
        Perfil perfil = archivos.leer(archivos.archivo(usuario, "perfil.dat"), Perfil.class);
        Preferencias prefs = cargarORestaurar(archivos.archivo(usuario, "preferencias.dat"), Preferencias.class, new Preferencias());
        Estadisticas stats = cargarORestaurar(archivos.archivo(usuario, "estadisticas.dat"), Estadisticas.class, new Estadisticas());
        Partida[] partidas = new Partida[Partida.MAX_PARTIDAS];
        for(int i = 1; i <= partidas.length; i++){
            File f = archivos.archivoPartida(usuario, i);
            if(!f.exists() && !new File(f.getPath() + ".danado").exists()) continue;
            try{
                partidas[i - 1] = archivos.leer(f, Partida.class);
            }catch(DatosException e){
                if(e.getCausa() == DatosException.Causa.DANADO) avisos.add("err.partida");
            }
        }
        perfil.marcarInicioSesion();
        archivos.guardar(archivos.archivo(usuario, "perfil.dat"), perfil);
        return new Sesion(this, perfil, prefs, stats, partidas);
    }

    private <T extends java.io.Serializable> T cargarORestaurar(File f, Class<T> tipo, T porDefecto) throws DatosException {
        try{
            return archivos.leer(f, tipo);
        }catch(DatosException e){
            avisos.add(e.getCausa().getClaveTexto());
            archivos.guardar(f, porDefecto);
            return porDefecto;
        }
    }

    public synchronized void guardarPerfil(Perfil p) throws DatosException {
        archivos.guardar(archivos.archivo(p.getUsuario(), "perfil.dat"), p);
    }
    public synchronized void guardarPreferencias(String u, Preferencias p) throws DatosException {
        archivos.guardar(archivos.archivo(u, "preferencias.dat"), p);
    }
    public synchronized void guardarEstadisticas(String u, Estadisticas e) throws DatosException {
        archivos.guardar(archivos.archivo(u, "estadisticas.dat"), e);
    }
    public synchronized void guardarPartida(String u, Partida p) throws DatosException {
        archivos.crearCarpetasUsuario(u);
        archivos.guardar(archivos.archivoPartida(u, p.getEspacio()), p);
    }
    public synchronized void eliminarPartida(String u, int espacio){
        archivos.borrarRecursivo(archivos.archivoPartida(u, espacio));
    }

    public synchronized void eliminarUsuario(String usuario){
        archivos.borrarRecursivo(archivos.carpetaUsuario(usuario));
    }

    public List<EntradaRanking> ranking(int maximo){
        List<File> encontrados = new ArrayList<File>();
        archivos.recolectar(archivos.carpetaUsuarios(), "estadisticas.dat", encontrados);
        List<EntradaRanking> tabla = new ArrayList<EntradaRanking>();
        for(File f : encontrados){
            String usuario = f.getParentFile().getName();
            try{
                Estadisticas e = archivos.leer(f, Estadisticas.class);
                Perfil p = archivos.leer(archivos.archivo(usuario, "perfil.dat"), Perfil.class);
                tabla.add(new EntradaRanking(usuario, p.getNombreCompleto(), e.getPuntajeGeneral(), e.getNivelesCompletados()));
            }catch(DatosException ex){
            }
        }
        Collections.sort(tabla);
        return tabla.size() > maximo ? new ArrayList<EntradaRanking>(tabla.subList(0, maximo)) : tabla;
    }
}
