package cuttherope.datos;

public enum ResultadoLogin {
    OK(null),
    CAMPOS_VACIOS("login.vacios"),
    USUARIO_INEXISTENTE("login.nouser"),
    CLAVE_INCORRECTA("login.badpass"),
    ARCHIVO_DANADO("err.danado");

    private final String claveTexto;
    ResultadoLogin(String claveTexto){ this.claveTexto = claveTexto; }
    public String getClaveTexto(){ return claveTexto; }
    public boolean permiteEntrar(){ return this == OK; }
}
