package cuttherope.datos;

import java.io.File;

public class DatosException extends Exception {
    private static final long serialVersionUID = 1L;

    public enum Causa {
        FALTANTE("err.faltante"),
        DANADO("err.danado"),
        ESCRITURA("err.escritura");

        private final String claveTexto;
        Causa(String claveTexto){ this.claveTexto = claveTexto; }
        public String getClaveTexto(){ return claveTexto; }
    }

    private final Causa causa;
    private final File archivo;

    public DatosException(Causa causa, File archivo, Throwable origen){
        super(causa + ": " + (archivo == null ? "?" : archivo.getPath()), origen);
        this.causa = causa;
        this.archivo = archivo;
    }

    public Causa getCausa(){ return causa; }
    public File getArchivo(){ return archivo; }
}
