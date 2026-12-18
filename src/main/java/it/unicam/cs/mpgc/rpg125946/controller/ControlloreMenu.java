package it.unicam.cs.mpgc.rpg125946.controller;

import it.unicam.cs.mpgc.rpg125946.exception.EccezioneDatabase;
import it.unicam.cs.mpgc.rpg125946.exception.EccezioneSalvataggioNonValido;
import it.unicam.cs.mpgc.rpg125946.model.game.FabbricaPartita;
import it.unicam.cs.mpgc.rpg125946.model.game.Partita;
import it.unicam.cs.mpgc.rpg125946.persistence.ArchivioSalvataggi;
import it.unicam.cs.mpgc.rpg125946.view.VistaGioco;

import java.util.Objects;
import java.util.function.Consumer;

public final class ControlloreMenu {
    private final VistaGioco vista;
    private final FabbricaPartita fabbrica;
    private final ArchivioSalvataggi archivio;
    private final Consumer<Partita> avvia;

    public ControlloreMenu(VistaGioco vista, FabbricaPartita fabbrica,
                           ArchivioSalvataggi archivio, Consumer<Partita> avvia) {
        this.vista = Objects.requireNonNull(vista);
        this.fabbrica = Objects.requireNonNull(fabbrica);
        this.archivio = Objects.requireNonNull(archivio);
        this.avvia = Objects.requireNonNull(avvia);
    }

    public void nuovaPartita() {
        avvia.accept(fabbrica.nuova());
    }

    public void caricaPartita() {
        try {
            archivio.carica().map(dati -> dati.ripristina(fabbrica))
                    .ifPresentOrElse(avvia, () -> vista.notifica("Nessuna partita salvata."));
        } catch (EccezioneDatabase | EccezioneSalvataggioNonValido e) {
            vista.notifica("Caricamento non riuscito. " + e.getMessage());
        }
    }
}
