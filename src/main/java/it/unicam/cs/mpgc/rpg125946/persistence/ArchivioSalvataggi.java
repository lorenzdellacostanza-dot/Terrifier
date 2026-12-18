package it.unicam.cs.mpgc.rpg125946.persistence;

import java.util.Optional;

public interface ArchivioSalvataggi {
    /** Sostituisce l'unico salvataggio solo se la scrittura è completa. */
    void salva(DatiSalvataggio dati);

    /** L'assenza di una partita è diversa da un errore di lettura. */
    Optional<DatiSalvataggio> carica();
}
