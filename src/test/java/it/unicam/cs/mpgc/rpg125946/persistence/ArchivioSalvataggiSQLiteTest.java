package it.unicam.cs.mpgc.rpg125946.persistence;

import it.unicam.cs.mpgc.rpg125946.exception.EccezioneDatabase;
import it.unicam.cs.mpgc.rpg125946.exception.EccezioneSalvataggioNonValido;
import it.unicam.cs.mpgc.rpg125946.model.combat.CalcolatoreDanno;
import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.FabbricaPartita;
import it.unicam.cs.mpgc.rpg125946.model.game.Partita;
import it.unicam.cs.mpgc.rpg125946.persistence.database.GestoreDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class ArchivioSalvataggiSQLiteTest {
    private final FabbricaPartita fabbrica = new FabbricaPartita(CalcolatoreDanno.standard());
    private final Partita partita = fabbrica.nuova();
    private GestoreDatabase database;
    private ArchivioSalvataggi archivio;

    @BeforeEach
    void prepara(@TempDir Path directory) {
        database = new GestoreDatabase(directory.resolve("partite").resolve("prova.db"));
        archivio = new ArchivioSalvataggiSQLite(database);
    }

    @Test
    void archivioInizialmenteVuoto() {
        assertTrue(archivio.carica().isEmpty());
    }

    @Test
    void mantieneStatoEDecisioniSuccessiveAncheDopoUnaRiapertura() {
        for (int i = 0; i < 3; i++) {
            partita.esegui(Azione.NORD);
        }
        partita.esegui(Azione.OVEST);
        partita.esegui(Azione.TORCIA);
        var dati = DatiSalvataggio.da(partita);
        archivio.salva(dati);
        var riaperto = new ArchivioSalvataggiSQLite(database);
        var caricata = riaperto.carica().orElseThrow().ripristina(fabbrica);
        assertEquals(dati, DatiSalvataggio.da(caricata));
        for (Azione azione : new Azione[]{Azione.OVEST, Azione.OVEST, Azione.USA_BENDA}) {
            partita.esegui(azione);
            caricata.esegui(azione);
            assertEquals(DatiSalvataggio.da(partita), DatiSalvataggio.da(caricata));
        }
    }

    @Test
    void sovrascriveSenzaDuplicareEConservaLaStanzaCorrente() {
        archivio.salva(DatiSalvataggio.da(partita));
        partita.esegui(Azione.NORD);
        partita.esegui(Azione.NORD);
        for (int i = 0; i < 8; i++) {
            partita.esegui(Azione.OVEST);
        }
        assertEquals(FabbricaPartita.ARCHIVIO, partita.mondo().corrente().nome());
        var aggiornati = DatiSalvataggio.da(partita);
        archivio.salva(aggiornati);
        assertEquals(aggiornati, DatiSalvataggio.da(archivio.carica().orElseThrow().ripristina(fabbrica)));
    }

    @Test
    void erroreDuranteUltimaScritturaLasciaIntattoIlVecchioSalvataggio() throws SQLException {
        var iniziali = DatiSalvataggio.da(partita);
        archivio.salva(iniziali);
        eseguiSql("""
                CREATE TRIGGER interrompi BEFORE INSERT ON nemici
                BEGIN SELECT RAISE(ABORT, 'errore simulato'); END
                """);
        partita.esegui(Azione.NORD);
        assertThrows(EccezioneDatabase.class, () -> archivio.salva(DatiSalvataggio.da(partita)));
        assertEquals(iniziali, archivio.carica().orElseThrow());
    }

    @Test
    void segnalaTipoSconosciuto() throws SQLException {
        archivio.salva(DatiSalvataggio.da(partita));
        eseguiSql("UPDATE inventario SET tipo = 'inesistente'");
        assertThrows(EccezioneSalvataggioNonValido.class, archivio::carica);
    }

    @Test
    void rifiutaPosizioniImpossibili() throws SQLException {
        archivio.salva(DatiSalvataggio.da(partita));
        eseguiSql("UPDATE giocatore SET x = -1");
        var corrotti = archivio.carica().orElseThrow();
        assertThrows(EccezioneSalvataggioNonValido.class, () -> corrotti.ripristina(fabbrica));
    }

    @Test
    void nonSovrascriveVersioniNonSupportate() throws SQLException {
        eseguiSql("PRAGMA user_version = 999");
        assertThrows(EccezioneSalvataggioNonValido.class, () -> archivio.salva(DatiSalvataggio.da(partita)));
    }

    private void eseguiSql(String sql) throws SQLException {
        try (var connessione = database.apri(); var comando = connessione.createStatement()) {
            comando.execute(sql);
        }
    }
}
