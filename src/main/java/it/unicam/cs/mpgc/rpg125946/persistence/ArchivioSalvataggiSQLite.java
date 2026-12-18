package it.unicam.cs.mpgc.rpg125946.persistence;

import it.unicam.cs.mpgc.rpg125946.exception.EccezioneDatabase;
import it.unicam.cs.mpgc.rpg125946.exception.EccezioneSalvataggioNonValido;
import it.unicam.cs.mpgc.rpg125946.persistence.dao.GiocatoreDAO;
import it.unicam.cs.mpgc.rpg125946.persistence.dao.InventarioDAO;
import it.unicam.cs.mpgc.rpg125946.persistence.dao.MondoDAO;
import it.unicam.cs.mpgc.rpg125946.persistence.dao.NemicoDAO;
import it.unicam.cs.mpgc.rpg125946.persistence.database.GestoreDatabase;
import it.unicam.cs.mpgc.rpg125946.persistence.database.InizializzatoreDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

public final class ArchivioSalvataggiSQLite implements ArchivioSalvataggi {
    private final GestoreDatabase database;
    private final InizializzatoreDatabase schema = new InizializzatoreDatabase();
    private final MondoDAO mondo = new MondoDAO();
    private final GiocatoreDAO giocatore = new GiocatoreDAO();
    private final InventarioDAO inventario = new InventarioDAO();
    private final NemicoDAO nemici = new NemicoDAO();

    public ArchivioSalvataggiSQLite(GestoreDatabase database) {
        this.database = Objects.requireNonNull(database);
    }

    @Override
    public void salva(DatiSalvataggio dati) {
        Objects.requireNonNull(dati);
        inTransazione(connessione -> {
            mondo.salva(connessione, dati.mondo());
            giocatore.salva(connessione, dati.giocatore());
            inventario.salva(connessione, dati.inventario());
            nemici.salva(connessione, dati.nemici());
            return null;
        });
    }

    @Override
    public Optional<DatiSalvataggio> carica() {
        try {
            return inTransazione(connessione -> {
                var progresso = mondo.carica(connessione);
                if (progresso.isEmpty()) {
                    return Optional.empty();
                }
                return Optional.of(new DatiSalvataggio(progresso.get(), giocatore.carica(connessione),
                        inventario.carica(connessione), nemici.carica(connessione)));
            });
        } catch (IllegalArgumentException e) {
            throw new EccezioneSalvataggioNonValido("Il salvataggio contiene un tipo sconosciuto.", e);
        }
    }

    private <T> T inTransazione(Operazione<T> operazione) {
        try (var connessione = database.apri()) {
            connessione.setAutoCommit(false);
            try {
                schema.inizializza(connessione);
                T esito = operazione.esegui(connessione);
                connessione.commit();
                return esito;
            } catch (SQLException | RuntimeException errore) {
                try {
                    connessione.rollback();
                } catch (SQLException erroreRollback) {
                    errore.addSuppressed(erroreRollback);
                }
                throw errore;
            }
        } catch (SQLException e) {
            throw new EccezioneDatabase("Operazione sul database non riuscita.", e);
        }
    }

    @FunctionalInterface
    private interface Operazione<T> {
        T esegui(Connection connessione) throws SQLException;
    }
}
