package it.unicam.cs.mpgc.rpg125946.model.combat;

import it.unicam.cs.mpgc.rpg125946.model.characters.Statistiche;

@FunctionalInterface
public interface CalcolatoreDanno {
    int calcola(Statistiche attaccante, Statistiche difensore);

    static CalcolatoreDanno standard() {
        return (attaccante, difensore) -> Math.max(1, attaccante.attacco() - difensore.difesa());
    }
}
