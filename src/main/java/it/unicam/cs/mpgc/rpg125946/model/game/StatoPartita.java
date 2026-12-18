package it.unicam.cs.mpgc.rpg125946.model.game;

public enum StatoPartita {
    IN_CORSO, VITTORIA, SCONFITTA;

    public boolean conclusa() {
        return this != IN_CORSO;
    }
}
