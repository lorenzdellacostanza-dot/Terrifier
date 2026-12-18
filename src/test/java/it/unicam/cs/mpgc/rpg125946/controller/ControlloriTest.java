package it.unicam.cs.mpgc.rpg125946.controller;

import it.unicam.cs.mpgc.rpg125946.exception.EccezioneDatabase;
import it.unicam.cs.mpgc.rpg125946.model.combat.CalcolatoreDanno;
import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;
import it.unicam.cs.mpgc.rpg125946.model.game.FabbricaPartita;
import it.unicam.cs.mpgc.rpg125946.model.game.StatoPartita;
import it.unicam.cs.mpgc.rpg125946.model.map.Visibilita;
import it.unicam.cs.mpgc.rpg125946.persistence.ArchivioSalvataggi;
import it.unicam.cs.mpgc.rpg125946.persistence.DatiSalvataggio;
import it.unicam.cs.mpgc.rpg125946.view.VistaGioco;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ControlloriTest implements VistaGioco, ArchivioSalvataggi {
    private final ControlloreGioco gioco = new ControlloreGioco(this, this,
            new ControlloreInventario(), new Visibilita());
    private final ControlloreMenu menu = new ControlloreMenu(this,
            new FabbricaPartita(CalcolatoreDanno.standard()), this, gioco::avvia);
    private DatiVisualizzazione schermata;
    private Set<Azione> disponibili;
    private DatiSalvataggio salvataggio;
    private String messaggio;
    private boolean erroreScrittura;

    @Test
    void seArchivioVuotoRestaNelMenu() {
        menu.caricaPartita();
        assertNull(schermata);
        assertEquals("Nessuna partita salvata.", messaggio);
    }

    @Test
    void salvaERiprendeDalTurnoCorretto() {
        menu.nuovaPartita();
        gioco.esegui(Azione.NORD);
        gioco.esegui(Azione.TORCIA);
        assertTrue(gioco.haModificheNonSalvate());
        gioco.salva();
        assertFalse(gioco.haModificheNonSalvate());
        gioco.esegui(Azione.ATTENDI);
        gioco.tornaAlMenu();
        assertNull(schermata);
        menu.caricaPartita();
        assertEquals(1, schermata.turno());
        assertFalse(schermata.indicatori().accesa());
    }

    @Test
    void abilitaLaBendaSoloDopoUnaFerita() {
        menu.nuovaPartita();
        assertEquals(Set.of(Azione.TORCIA), disponibili);
        raggiungiGuardia();
        assertTrue(disponibili.contains(Azione.USA_BENDA));
        gioco.esegui(Azione.USA_BENDA);
        assertFalse(disponibili.contains(Azione.USA_BENDA));
    }

    @Test
    void unErroreNonFaPerdereLeModifiche() {
        menu.nuovaPartita();
        gioco.esegui(Azione.TORCIA);
        erroreScrittura = true;
        gioco.salva();
        assertTrue(gioco.haModificheNonSalvate());
        assertTrue(messaggio.contains("non riuscito"));
        assertNotNull(schermata);
    }

    @Test
    void dopoLaSconfittaIgnoraIComandi() {
        menu.nuovaPartita();
        raggiungiGuardia();
        for (int i = 0; i < 15; i++) {
            gioco.esegui(Azione.ATTENDI);
        }
        assertEquals(StatoPartita.SCONFITTA, schermata.stato());
        gioco.salva();
        assertNull(salvataggio);
    }

    private void raggiungiGuardia() {
        for (int i = 0; i < 3; i++) {
            gioco.esegui(Azione.NORD);
        }
    }

    @Override
    public void mostraMenu() {
        schermata = null;
    }

    @Override
    public void mostraPartita(DatiVisualizzazione dati, Set<Azione> azioniInventario) {
        schermata = dati;
        disponibili = azioniInventario;
    }

    @Override
    public void mostraFinePartita(DatiVisualizzazione dati) {
        schermata = dati;
    }

    @Override
    public void notifica(String messaggio) {
        this.messaggio = messaggio;
    }

    @Override
    public void salva(DatiSalvataggio dati) {
        if (erroreScrittura) {
            throw new EccezioneDatabase("Disco pieno", new IOException());
        }
        salvataggio = dati;
    }

    @Override
    public Optional<DatiSalvataggio> carica() {
        return Optional.ofNullable(salvataggio);
    }
}
