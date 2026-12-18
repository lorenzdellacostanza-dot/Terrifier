package it.unicam.cs.mpgc.rpg125946.controller;

import it.unicam.cs.mpgc.rpg125946.exception.EccezioneDatabase;
import it.unicam.cs.mpgc.rpg125946.exception.EccezioneSalvataggioNonValido;
import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;
import it.unicam.cs.mpgc.rpg125946.model.game.Partita;
import it.unicam.cs.mpgc.rpg125946.model.map.Visibilita;
import it.unicam.cs.mpgc.rpg125946.persistence.ArchivioSalvataggi;
import it.unicam.cs.mpgc.rpg125946.persistence.DatiSalvataggio;
import it.unicam.cs.mpgc.rpg125946.view.VistaGioco;

import java.util.Objects;

public final class ControlloreGioco {
    private final VistaGioco vista;
    private final ArchivioSalvataggi archivio;
    private final ControlloreInventario inventario;
    private final Visibilita visibilita;
    private Partita partita;
    private boolean modificata;

    public ControlloreGioco(VistaGioco vista, ArchivioSalvataggi archivio,
                            ControlloreInventario inventario, Visibilita visibilita) {
        this.vista = Objects.requireNonNull(vista);
        this.archivio = Objects.requireNonNull(archivio);
        this.inventario = Objects.requireNonNull(inventario);
        this.visibilita = Objects.requireNonNull(visibilita);
    }

    public void avvia(Partita partita) {
        this.partita = Objects.requireNonNull(partita);
        modificata = false;
        aggiornaVista();
    }

    public void esegui(Azione azione) {
        if (!inCorso()) {
            return;
        }
        int turno = partita.turno();
        boolean torcia = partita.giocatore().torcia().accesa();
        partita.esegui(azione);
        modificata |= turno != partita.turno() || torcia != partita.giocatore().torcia().accesa();
        aggiornaVista();
    }

    public void salva() {
        if (!inCorso()) {
            return;
        }
        try {
            archivio.salva(DatiSalvataggio.da(partita));
            modificata = false;
            vista.notifica("Partita salvata al turno " + partita.turno() + ".");
        } catch (EccezioneDatabase | EccezioneSalvataggioNonValido e) {
            vista.notifica("Salvataggio non riuscito. " + e.getMessage());
        }
    }

    public boolean haModificheNonSalvate() {
        return inCorso() && modificata;
    }

    public void tornaAlMenu() {
        partita = null;
        modificata = false;
        vista.mostraMenu();
    }

    private boolean inCorso() {
        return partita != null && !partita.stato().conclusa();
    }

    private void aggiornaVista() {
        var dati = DatiVisualizzazione.da(partita, visibilita);
        if (dati.stato().conclusa()) {
            vista.mostraFinePartita(dati);
        } else {
            vista.mostraPartita(dati, inventario.disponibili(dati));
        }
    }
}
