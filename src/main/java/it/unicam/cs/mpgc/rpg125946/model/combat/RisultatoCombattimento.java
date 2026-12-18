package it.unicam.cs.mpgc.rpg125946.model.combat;

import java.util.Objects;

public record RisultatoCombattimento(String attaccante, String bersaglio, int danno, boolean sconfitto) {
    public RisultatoCombattimento {
        Objects.requireNonNull(attaccante);
        Objects.requireNonNull(bersaglio);
        if (danno < 0) {
            throw new IllegalArgumentException("Danno negativo");
        }
    }
}
