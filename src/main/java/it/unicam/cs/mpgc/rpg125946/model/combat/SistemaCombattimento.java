package it.unicam.cs.mpgc.rpg125946.model.combat;

import it.unicam.cs.mpgc.rpg125946.model.characters.Personaggio;

import java.util.Objects;

public final class SistemaCombattimento {
    private final CalcolatoreDanno calcolatore;

    public SistemaCombattimento(CalcolatoreDanno calcolatore) {
        this.calcolatore = Objects.requireNonNull(calcolatore);
    }

    public RisultatoCombattimento attacca(Personaggio attaccante, Personaggio bersaglio) {
        if (!attaccante.inVita() || !bersaglio.inVita()) {
            throw new IllegalStateException("Entrambi i personaggi devono essere vivi");
        }
        if (!attaccante.posizione().adiacenteA(bersaglio.posizione())) {
            throw new IllegalArgumentException("Il bersaglio deve essere adiacente");
        }
        int danno = calcolatore.calcola(attaccante.statistiche(), bersaglio.statistiche());
        int inflitto = bersaglio.subisciDanno(danno);
        return new RisultatoCombattimento(attaccante.nome(), bersaglio.nome(), inflitto, !bersaglio.inVita());
    }
}
