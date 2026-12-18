package it.unicam.cs.mpgc.rpg125946.model.items;

import it.unicam.cs.mpgc.rpg125946.model.characters.Salute;

public final class Benda extends Oggetto implements Consumabile<Salute> {
    public static final int CURA = 12;

    public Benda() {
        super("Benda", "Recupera fino a " + CURA + " punti salute.");
    }

    @Override
    public boolean usa(Salute salute) {
        return salute.cura(CURA) > 0;
    }
}
