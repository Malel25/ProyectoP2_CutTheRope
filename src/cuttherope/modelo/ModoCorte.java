package cuttherope.modelo;

import cuttherope.util.Textos;

public enum ModoCorte {
    CLIC("ctl.clic", false),
    ARRASTRE("ctl.arrastre", true);

    private final String claveTexto;
    private final boolean arrastre;

    ModoCorte(String claveTexto, boolean arrastre){
        this.claveTexto = claveTexto;
        this.arrastre = arrastre;
    }

    public String getClaveTexto(){ return claveTexto; }
    public boolean permiteArrastre(){ return arrastre; }

    @Override
    public String toString(){ return Textos.t(claveTexto); }
}
