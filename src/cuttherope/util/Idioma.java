package cuttherope.util;

public enum Idioma {
    ESPANOL("es", "Espanol"),
    INGLES("en", "English");

    private final String codigo;
    private final String nombre;

    Idioma(String codigo, String nombre){ this.codigo = codigo; this.nombre = nombre; }

    public String getCodigo(){ return codigo; }

    public static Idioma desdeCodigo(String codigo){
        for(Idioma i : values()) if(i.codigo.equalsIgnoreCase(codigo)) return i;
        return ESPANOL;
    }

    @Override
    public String toString(){ return nombre; }
}
