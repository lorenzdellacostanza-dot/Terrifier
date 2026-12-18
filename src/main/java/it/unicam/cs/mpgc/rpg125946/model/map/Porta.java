package it.unicam.cs.mpgc.rpg125946.model.map;

import java.util.Objects;

public record Porta(String destinazione, Posizione arrivo) {
    public Porta {
        if (destinazione == null || destinazione.isBlank()) {
            throw new IllegalArgumentException("Destinazione mancante");
        }
        Objects.requireNonNull(arrivo);
    }
}
