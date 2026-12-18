package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;

import java.util.Set;

public interface VistaGioco {
    void mostraMenu();

    void mostraPartita(DatiVisualizzazione dati, Set<Azione> azioniInventario);

    void mostraFinePartita(DatiVisualizzazione dati);

    void notifica(String messaggio);
}
