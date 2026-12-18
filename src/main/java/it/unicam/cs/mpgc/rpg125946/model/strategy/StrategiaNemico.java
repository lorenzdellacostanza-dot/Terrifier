package it.unicam.cs.mpgc.rpg125946.model.strategy;

import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;

@FunctionalInterface
public interface StrategiaNemico {
    /** Propone un passo adiacente oppure l'origine per attendere. */
    Posizione prossimoPasso(ContestoTurno contesto);
}
