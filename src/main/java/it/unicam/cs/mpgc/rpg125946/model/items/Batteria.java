package it.unicam.cs.mpgc.rpg125946.model.items;

public final class Batteria extends Oggetto implements Consumabile<Torcia> {
    public static final int CARICA = 20;

    public Batteria() {
        super("Batteria", "Ripristina fino a " + CARICA + " unità di carica.");
    }

    @Override
    public boolean usa(Torcia torcia) {
        return torcia.ricarica(CARICA);
    }
}
