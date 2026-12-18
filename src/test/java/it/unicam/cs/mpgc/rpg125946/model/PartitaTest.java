package it.unicam.cs.mpgc.rpg125946.model;

import it.unicam.cs.mpgc.rpg125946.model.combat.CalcolatoreDanno;
import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;
import it.unicam.cs.mpgc.rpg125946.model.game.FabbricaPartita;
import it.unicam.cs.mpgc.rpg125946.model.game.Partita;
import it.unicam.cs.mpgc.rpg125946.model.game.StatoPartita;
import it.unicam.cs.mpgc.rpg125946.model.items.Fusibile;
import it.unicam.cs.mpgc.rpg125946.model.map.Casella;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import it.unicam.cs.mpgc.rpg125946.model.map.Stanza;
import it.unicam.cs.mpgc.rpg125946.model.map.Visibilita;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static it.unicam.cs.mpgc.rpg125946.model.game.Azione.*;
import static org.junit.jupiter.api.Assertions.*;

class PartitaTest {
    private final FabbricaPartita fabbrica = new FabbricaPartita(CalcolatoreDanno.standard());
    private final Partita partita = fabbrica.nuova();

    @Test
    void comandiInefficaciNonConsumanoTurni() {
        partita.esegui(USA_BENDA);
        partita.esegui(USA_BATTERIA);
        partita.esegui(TORCIA);
        assertEquals(0, partita.turno());
        avanza(OVEST, 2);
        partita.esegui(OVEST);
        assertEquals(new Posizione(4, 6), partita.giocatore().posizione());
        assertEquals(2, partita.turno());
    }

    @Test
    void nienteDuplicatiENienteUscitaConUnSoloFusibile() {
        avanza(NORD, 3);
        avanza(SUD, 1);
        avanza(NORD, 3);
        int turno = partita.turno();
        partita.esegui(NORD);
        assertEquals(turno, partita.turno());
        assertEquals(1, partita.giocatore().inventario().quantita(Fusibile.class));
        assertEquals(StatoPartita.IN_CORSO, partita.stato());
        assertEquals(0, fabbrica.nuova().giocatore().inventario().quantita(Fusibile.class));
    }

    @Test
    void fugaCompletaConCombattimentoERitornoTraStanze() {
        avanza(NORD, 3);
        avanza(SUD, 1);
        avanza(OVEST, 6);
        assertEquals(FabbricaPartita.ARCHIVIO, partita.mondo().corrente().nome());
        avanza(OVEST, 10);
        avanza(NORD, 2);
        assertTrue(partita.giocatore().esperienza().punti() > 0);
        partita.esegui(USA_BENDA);
        avanza(SUD, 2);
        avanza(EST, 22);
        assertEquals(FabbricaPartita.OFFICINA, partita.mondo().corrente().nome());
        avanza(EST, 9);
        avanza(SUD, 2);
        avanza(EST, 1);
        assertEquals(3, partita.giocatore().inventario().quantita(Fusibile.class));
        avanza(OVEST, 1);
        avanza(NORD, 2);
        avanza(OVEST, 15);
        avanza(NORD, 4);
        verificaFine(StatoPartita.VITTORIA);
    }

    @Test
    void attendereAccantoAllaGuardiaPortaAllaSconfitta() {
        avanza(NORD, 3);
        for (int i = 0; i < 15; i++) {
            partita.esegui(ATTENDI);
        }
        verificaFine(StatoPartita.SCONFITTA);
    }

    @Test
    void ilMuroFermaLaLuce() {
        var muro = new Posizione(1, 0);
        var stanza = new Stanza("Corridoio", 4, 1, Map.of(muro, Casella.MURO));
        var visibili = new Visibilita().visibili(stanza, new Posizione(0, 0), true);
        assertTrue(visibili.contains(muro));
        assertFalse(visibili.contains(new Posizione(2, 0)));
    }

    @Test
    void laVistaNonRivelaNemiciAlBuioENonModificaIlModello() {
        var luce = new Visibilita();
        var prima = DatiVisualizzazione.da(partita, luce);
        partita.esegui(TORCIA);
        var dopo = DatiVisualizzazione.da(partita, luce);
        assertFalse(prima.mappa().nemici().isEmpty());
        assertTrue(dopo.mappa().nemici().isEmpty());
        assertTrue(dopo.mappa().oggetti().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> prima.mappa().griglia().clear());
    }

    private void verificaFine(StatoPartita atteso) {
        assertEquals(atteso, partita.stato());
        int turno = partita.turno();
        partita.esegui(ATTENDI);
        assertEquals(turno, partita.turno());
    }

    /** Un attacco in mischia occupa un turno ma non sposta il giocatore. */
    private void avanza(Azione direzione, int passi) {
        for (int i = 0; i < passi; i++) {
            Posizione partenza = partita.giocatore().posizione();
            for (int tentativo = 0; tentativo < 5 && partenza.equals(partita.giocatore().posizione()); tentativo++) {
                partita.esegui(direzione);
            }
            assertNotEquals(partenza, partita.giocatore().posizione(),
                    () -> partita.mondo().corrente().nome() + " " + direzione + " " + partita.eventi());
        }
    }
}
