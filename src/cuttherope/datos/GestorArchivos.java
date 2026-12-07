package cuttherope.datos;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class GestorArchivos {
    private final File raiz;

    public GestorArchivos(String carpetaRaiz){ this.raiz = new File(carpetaRaiz); }

    public File carpetaUsuarios(){ return new File(raiz, "usuarios"); }
    public File carpetaUsuario(String usuario){ return new File(carpetaUsuarios(), usuario); }
    public File carpetaPartidas(String usuario){ return new File(carpetaUsuario(usuario), "partidas"); }
    public File archivo(String usuario, String nombre){ return new File(carpetaUsuario(usuario), nombre); }
    public File archivoPartida(String usuario, int slot){
        return new File(carpetaPartidas(usuario), "partida" + slot + ".dat");
    }

    public void verificarEstructura() throws DatosException {
        File usuarios = carpetaUsuarios();
        if(!usuarios.isDirectory() && !usuarios.mkdirs()){
            throw new DatosException(DatosException.Causa.ESCRITURA, usuarios, null);
        }
    }

    public void crearCarpetasUsuario(String usuario) throws DatosException {
        File partidas = carpetaPartidas(usuario);
        if(!partidas.isDirectory() && !partidas.mkdirs()){
            throw new DatosException(DatosException.Causa.ESCRITURA, partidas, null);
        }
    }

    public void guardar(File destino, Serializable objeto) throws DatosException {
        File temporal = new File(destino.getPath() + ".tmp");
        try{
            ObjectOutputStream salida = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(temporal)));
            try{
                salida.writeObject(objeto);
            }finally{
                salida.close();
            }
            Files.move(temporal.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }catch(IOException e){
            throw new DatosException(DatosException.Causa.ESCRITURA, destino, e);
        }
    }

    public <T> T leer(File origen, Class<T> tipo) throws DatosException {
        if(!origen.isFile()) throw new DatosException(DatosException.Causa.FALTANTE, origen, null);
        try{
            ObjectInputStream entrada = new ObjectInputStream(new BufferedInputStream(new FileInputStream(origen)));
            try{
                return tipo.cast(entrada.readObject());
            }finally{
                entrada.close();
            }
        }catch(IOException e){
            origen.renameTo(new File(origen.getPath() + ".danado"));
            throw new DatosException(DatosException.Causa.DANADO, origen, e);
        }catch(ClassNotFoundException e){
            origen.renameTo(new File(origen.getPath() + ".danado"));
            throw new DatosException(DatosException.Causa.DANADO, origen, e);
        }catch(ClassCastException e){
            origen.renameTo(new File(origen.getPath() + ".danado"));
            throw new DatosException(DatosException.Causa.DANADO, origen, e);
        }
    }

    public void borrarRecursivo(File objetivo){
        if(objetivo.isDirectory()){
            File[] hijos = objetivo.listFiles();
            if(hijos != null){
                for(File hijo : hijos) borrarRecursivo(hijo);
            }
        }
        objetivo.delete();
    }

    public void recolectar(File carpeta, String nombreBuscado, List<File> resultado){
        File[] hijos = carpeta.listFiles();
        if(hijos == null) return;
        for(File hijo : hijos){
            if(hijo.isDirectory()) recolectar(hijo, nombreBuscado, resultado);
            else if(hijo.getName().equals(nombreBuscado)) resultado.add(hijo);
        }
    }
}
