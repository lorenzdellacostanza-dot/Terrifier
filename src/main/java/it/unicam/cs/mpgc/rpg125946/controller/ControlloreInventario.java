package it.unicam.cs.mpgc.rpg125946.controller;

import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;
import it.unicam.cs.mpgc.rpg125946.model.items.Torcia;

import java.util.EnumSet;
import java.util.Set;

public final class ControlloreInventario {
    public Set<Azione> disponibili(DatiVisualizzazione dati) {
        if (dati.stato().conclusa()) {
            return Set.of();
        }
        var azioni = EnumSet.noneOf(Azione.class);
        var stato = dati.indicatori();
        var zaino = dati.zaino();
        if (zaino.bende() > 0 && stato.salute() < stato.massima()) {
            azioni.add(Azione.USA_BENDA);
        }
        if (zaino.batterie() > 0 && stato.carica() < Torcia.CAPACITA) {
            azioni.add(Azione.USA_BATTERIA);
        }
        if (stato.carica() > 0) {
            azioni.add(Azione.TORCIA);
        }
        return Set.copyOf(azioni);
    }
}
