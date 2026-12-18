package it.unicam.cs.mpgc.rpg125946.model.map;

public enum TipoCasella {
    PAVIMENTO(true), MURO(false), PORTA(true), USCITA(true);

    private final boolean percorribile;

    TipoCasella(boolean percorribile) {
        this.percorribile = percorribile;
    }

    public boolean percorribile() {
        return percorribile;
    }
}
