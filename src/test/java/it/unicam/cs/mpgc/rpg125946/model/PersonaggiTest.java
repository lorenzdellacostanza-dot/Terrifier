package it.unicam.cs.mpgc.rpg125946.model;

import it.unicam.cs.mpgc.rpg125946.model.characters.Esperienza;
import it.unicam.cs.mpgc.rpg125946.model.characters.Giocatore;
import it.unicam.cs.mpgc.rpg125946.model.characters.Nemico;
import it.unicam.cs.mpgc.rpg125946.model.characters.Salute;
import it.unicam.cs.mpgc.rpg125946.model.characters.TipoNemico;
import it.unicam.cs.mpgc.rpg125946.model.combat.CalcolatoreDanno;
import it.unicam.cs.mpgc.rpg125946.model.combat.SistemaCombattimento;
import it.unicam.cs.mpgc.rpg125946.model.items.Batteria;
import it.unicam.cs.mpgc.rpg125946.model.items.Benda;
import it.unicam.cs.mpgc.rpg125946.model.items.Torcia;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonaggiTest {
    private final Giocatore eroe = new Giocatore(new Posizione(1, 1));
    private final Nemico guardia = new Nemico(TipoNemico.GUARDIA, new Posizione(1, 2));

    @Test
    void saluteRispettaLimitiESconfitta() {
        var salute = new Salute(10, 7);
        assertEquals(3, salute.cura(Integer.MAX_VALUE));
        assertEquals(10, salute.subisciDanno(40));
        assertFalse(salute.inVita());
        assertEquals(0, salute.cura(1));
        assertThrows(IllegalArgumentException.class, () -> salute.subisciDanno(-1));
        assertThrows(IllegalArgumentException.class, () -> new Salute(10, 11));
    }

    @Test
    void bonusDiPiuLivelliNonSiAccumulanoTraLetture() {
        var base = eroe.statistiche();
        eroe.esperienza().aggiungi(2 * Esperienza.PUNTI_PER_LIVELLO);
        assertEquals(3, eroe.esperienza().livello());
        assertEquals(base.attacco() + 2, eroe.statistiche().attacco());
        assertEquals(base.perLivello(3), eroe.statistiche());
        assertThrows(IllegalArgumentException.class, () -> eroe.esperienza().aggiungi(-5));
    }

    @Test
    void bendaRestaNelloZainoSeLaSaluteECompleta() {
        eroe.inventario().aggiungi(new Benda());
        assertFalse(eroe.usaBenda());
        assertThrows(UnsupportedOperationException.class, () -> eroe.inventario().contenuto().clear());
        eroe.subisciDanno(15);
        assertTrue(eroe.usaBenda());
        assertEquals(eroe.saluteMassima() - 15 + Benda.CURA, eroe.puntiSalute());
        assertFalse(eroe.usaBenda());
    }

    @Test
    void torciaEsauritaRichiedeRicaricaEAccensione() {
        eroe.inventario().aggiungi(new Batteria());
        assertFalse(eroe.usaBatteria());
        Torcia torcia = eroe.torcia();
        for (int i = 0; i < Torcia.CAPACITA; i++) {
            torcia.consumaTurno();
        }
        assertFalse(torcia.accesa());
        assertFalse(torcia.cambiaStato());
        assertTrue(eroe.usaBatteria());
        assertTrue(torcia.cambiaStato());
        assertEquals(Batteria.CARICA, torcia.carica());
    }

    @Test
    void colpoRiportaSoloIlDannoEffettivo() {
        var sistema = new SistemaCombattimento((a, d) -> 99);
        var esito = sistema.attacca(eroe, guardia);
        assertEquals(guardia.saluteMassima(), esito.danno());
        assertTrue(esito.sconfitto());
        assertThrows(IllegalStateException.class, () -> sistema.attacca(guardia, eroe));
    }

    @Test
    void nonSiAttaccaInDiagonale() {
        var sistema = new SistemaCombattimento(CalcolatoreDanno.standard());
        guardia.spostaIn(new Posizione(2, 2));
        assertThrows(IllegalArgumentException.class, () -> sistema.attacca(eroe, guardia));
    }
}
