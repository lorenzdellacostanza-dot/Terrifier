package it.unicam.cs.mpgc.rpg125946.model.strategy;

import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;

import java.util.Objects;
import java.util.Set;

public record ContestoTurno(Posizione origine, Posizione obiettivo, int turno, Set<Posizione> libere) {
    public ContestoTurno {
        Objects.requireNonNull(origine);
        Objects.requireNonNull(obiettivo);
        if (turno < 0) {
            throw new IllegalArgumentException("Turno negativo");
        }
        libere = Set.copyOf(libere);
    }

    public boolean passoValido(Posizione passo) {
        return origine.adiacenteA(passo) && libere.contains(passo) && !obiettivo.equals(passo);
    }
}
