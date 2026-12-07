package cuttherope.datos;

public enum ReglaClave {
    LONGITUD("regla.longitud"){
        @Override public boolean cumple(String c){ return c.length() >= 8; }
    },
    MAYUSCULA("regla.mayuscula"){
        @Override public boolean cumple(String c){ return existe(c, 'A', 'Z'); }
    },
    MINUSCULA("regla.minuscula"){
        @Override public boolean cumple(String c){ return existe(c, 'a', 'z'); }
    },
    NUMERO("regla.numero"){
        @Override public boolean cumple(String c){ return existe(c, '0', '9'); }
    },
    SIMBOLO("regla.simbolo"){
        @Override public boolean cumple(String c){
            for(char ch : c.toCharArray()) if(!Character.isLetterOrDigit(ch) && !Character.isWhitespace(ch)) return true;
            return false;
        }
    };

    private final String claveTexto;

    ReglaClave(String claveTexto){ this.claveTexto = claveTexto; }

    public String getClaveTexto(){ return claveTexto; }

    public abstract boolean cumple(String clave);

    private static boolean existe(String c, char desde, char hasta){
        for(char ch : c.toCharArray()) if(ch >= desde && ch <= hasta) return true;
        return false;
    }

    public static boolean todasCumplen(String clave){
        for(ReglaClave r : values()) if(!r.cumple(clave)) return false;
        return true;
    }
}
