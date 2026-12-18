package it.unicam.cs.mpgc.rpg125946.model.strategy;

import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;

/** La guardia resta di presidio e combatte solo a distanza ravvicinata. */
public final class StrategiaGuardia implements StrategiaNemico {
    @Override
    public Posizione prossimoPasso(ContestoTurno contesto) {
        return contesto.origine();
    }
}
