package it.unicam.cs.mpgc.rpg125946.model.game;

import it.unicam.cs.mpgc.rpg125946.model.map.Direzione;

import java.util.Optional;

public enum Azione {
    NORD(Direzione.NORD), EST(Direzione.EST), SUD(Direzione.SUD), OVEST(Direzione.OVEST),
    ATTENDI, TORCIA, USA_BENDA, USA_BATTERIA;

    private final Optional<Direzione> direzione;

    Azione() {
        direzione = Optional.empty();
    }

    Azione(Direzione direzione) {
        this.direzione = Optional.of(direzione);
    }

    public Optional<Direzione> direzione() {
        return direzione;
    }
}
