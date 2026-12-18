package it.unicam.cs.mpgc.rpg125946.model.game;

import it.unicam.cs.mpgc.rpg125946.model.characters.Giocatore;
import it.unicam.cs.mpgc.rpg125946.model.characters.Nemico;
import it.unicam.cs.mpgc.rpg125946.model.items.Fusibile;
import it.unicam.cs.mpgc.rpg125946.model.map.Direzione;
import it.unicam.cs.mpgc.rpg125946.model.map.Mondo;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import it.unicam.cs.mpgc.rpg125946.model.map.Stanza;
import it.unicam.cs.mpgc.rpg125946.model.map.TipoCasella;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Partita {
    private final Mondo mondo;
    private final Giocatore giocatore;
    private final GestoreTurni turni;
    private final int fusibiliRichiesti;
    private final List<String> eventi = new ArrayList<>();
    private StatoPartita stato = StatoPartita.IN_CORSO;

    public Partita(Mondo mondo, Giocatore giocatore, GestoreTurni turni, int fusibiliRichiesti) {
        this.mondo = Objects.requireNonNull(mondo);
        this.giocatore = Objects.requireNonNull(giocatore);
        this.turni = Objects.requireNonNull(turni);
        this.fusibiliRichiesti = fusibiliRichiesti;
        Stanza stanza = mondo.corrente();
        Posizione posizione = giocatore.posizione();
        if (fusibiliRichiesti < 1 || !giocatore.inVita() || !stanza.percorribile(posizione)
                || stanza.casella(posizione).tipo() == TipoCasella.USCITA
                || stanza.nemicoIn(posizione).isPresent()) {
            throw new IllegalArgumentException("Configurazione iniziale non valida");
        }
    }

    public Mondo mondo() {
        return mondo;
    }

    public Giocatore giocatore() {
        return giocatore;
    }

    public int turno() {
        return turni.numero();
    }

    public int fusibiliRichiesti() {
        return fusibiliRichiesti;
    }

    public StatoPartita stato() {
        return stato;
    }

    public List<String> eventi() {
        return List.copyOf(eventi);
    }

    /** Un comando impossibile o il pulsante della torcia non fanno avanzare i nemici. */
    public void esegui(Azione azione) {
        Objects.requireNonNull(azione);
        if (stato.conclusa()) {
            return;
        }
        eventi.clear();
        boolean avanza = switch (azione) {
            case NORD, EST, SUD, OVEST -> muovi(azione.direzione().orElseThrow());
            case USA_BENDA -> comunica(giocatore.usaBenda(), "Benda utilizzata.", "Benda assente o salute piena.");
            case USA_BATTERIA -> comunica(giocatore.usaBatteria(), "Torcia ricaricata.", "Batteria assente o torcia piena.");
            case ATTENDI -> true;
            case TORCIA -> {
                if (!giocatore.torcia().cambiaStato()) {
                    eventi.add("Torcia scarica. Usa una batteria.");
                }
                yield false;
            }
        };
        if (avanza) {
            concludiTurno();
        }
    }

    private boolean comunica(boolean riuscita, String successo, String errore) {
        eventi.add(riuscita ? successo : errore);
        return riuscita;
    }

    private boolean muovi(Direzione direzione) {
        Stanza stanza = mondo.corrente();
        Posizione passo = giocatore.posizione().sposta(direzione);
        if (!stanza.percorribile(passo)) {
            eventi.add("Il muro blocca il passaggio.");
            return false;
        }
        var nemico = stanza.nemicoIn(passo);
        if (nemico.isPresent()) {
            attacca(nemico.get());
            return true;
        }
        if (stanza.casella(passo).tipo() == TipoCasella.USCITA) {
            return provaUscita(passo);
        }
        if (stanza.casella(passo).porta().isPresent()) {
            giocatore.spostaIn(mondo.attraversa(passo));
            eventi.add("Entri in " + mondo.corrente().nome() + ".");
        } else {
            giocatore.spostaIn(passo);
            stanza.raccogli(passo).ifPresent(oggetto -> {
                giocatore.inventario().aggiungi(oggetto);
                eventi.add("Hai raccolto: " + oggetto.nome() + ".");
            });
        }
        return true;
    }

    private void attacca(Nemico nemico) {
        var colpo = turni.colpisci(giocatore, nemico);
        eventi.add(colpo.bersaglio() + " perde " + colpo.danno() + " PS.");
        if (colpo.sconfitto()) {
            eventi.add("Nemico sconfitto. +" + nemico.tipo().premio() + " PE.");
        }
    }

    private boolean provaUscita(Posizione passo) {
        int mancanti = fusibiliRichiesti - giocatore.inventario().quantita(Fusibile.class);
        if (mancanti > 0) {
            eventi.add("Uscita senza corrente. Fusibili mancanti: " + mancanti + ".");
            return false;
        }
        giocatore.spostaIn(passo);
        stato = StatoPartita.VITTORIA;
        return true;
    }

    private void concludiTurno() {
        var colpi = turni.concludi(giocatore, mondo.corrente(), stato == StatoPartita.VITTORIA);
        for (var colpo : colpi) {
            eventi.add(colpo.attaccante() + " ti infligge " + colpo.danno() + " danni.");
        }
        if (!giocatore.inVita()) {
            stato = StatoPartita.SCONFITTA;
        }
    }
}
