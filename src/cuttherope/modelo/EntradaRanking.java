package cuttherope.modelo;

public class EntradaRanking implements Comparable<EntradaRanking> {
    private final String usuario;
    private final String nombreCompleto;
    private final int puntaje;
    private final int niveles;

    public EntradaRanking(String usuario, String nombreCompleto, int puntaje, int niveles){
        this.usuario = usuario;
        this.nombreCompleto = nombreCompleto;
        this.puntaje = puntaje;
        this.niveles = niveles;
    }

    public String getUsuario(){ return usuario; }
    public String getNombreCompleto(){ return nombreCompleto; }
    public int getPuntaje(){ return puntaje; }
    public int getNiveles(){ return niveles; }

    @Override
    public int compareTo(EntradaRanking otro){
        if(puntaje != otro.puntaje) return Integer.compare(otro.puntaje, puntaje);
        return usuario.compareToIgnoreCase(otro.usuario);
    }
}
