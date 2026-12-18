package it.unicam.cs.mpgc.rpg125946.model.game;

import it.unicam.cs.mpgc.rpg125946.model.characters.Giocatore;
import it.unicam.cs.mpgc.rpg125946.model.characters.Nemico;
import it.unicam.cs.mpgc.rpg125946.model.combat.RisultatoCombattimento;
import it.unicam.cs.mpgc.rpg125946.model.combat.SistemaCombattimento;
import it.unicam.cs.mpgc.rpg125946.model.map.Stanza;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class GestoreTurni {
    private final SistemaCombattimento combattimento;
    private int numero;

    public GestoreTurni(SistemaCombattimento combattimento, int numero) {
        if (numero < 0) {
            throw new IllegalArgumentException("Turno non valido");
        }
        this.combattimento = Objects.requireNonNull(combattimento);
        this.numero = numero;
    }

    public int numero() {
        return numero;
    }

    public RisultatoCombattimento colpisci(Giocatore giocatore, Nemico bersaglio) {
        var colpo = combattimento.attacca(giocatore, bersaglio);
        if (colpo.sconfitto()) {
            giocatore.esperienza().aggiungi(bersaglio.tipo().premio());
        }
        return colpo;
    }

    /** Ogni avversario vivo nella stanza compie al massimo un'azione. */
    public List<RisultatoCombattimento> concludi(Giocatore giocatore, Stanza stanza, boolean alSicuro) {
        numero = Math.incrementExact(numero);
        giocatore.torcia().consumaTurno();
        if (alSicuro) {
            return List.of();
        }
        List<RisultatoCombattimento> colpi = new ArrayList<>();
        for (Nemico nemico : stanza.nemiciVivi()) {
            if (!giocatore.inVita()) {
                break;
            }
            if (nemico.posizione().adiacenteA(giocatore.posizione())) {
                colpi.add(combattimento.attacca(nemico, giocatore));
            } else {
                var libere = stanza.celleLiberePerNemici(giocatore.posizione());
                nemico.avanzaVerso(giocatore.posizione(), numero, libere);
            }
        }
        return List.copyOf(colpi);
    }
}
