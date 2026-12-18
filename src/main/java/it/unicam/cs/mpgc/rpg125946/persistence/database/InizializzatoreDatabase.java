package it.unicam.cs.mpgc.rpg125946.persistence.database;

import it.unicam.cs.mpgc.rpg125946.exception.EccezioneSalvataggioNonValido;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class InizializzatoreDatabase {
    private static final int VERSIONE = 1;

    public void inizializza(Connection connessione) throws SQLException {
        try (Statement sql = connessione.createStatement()) {
            int versione = leggiVersione(sql);
            if (versione == VERSIONE) {
                return;
            }
            if (versione != 0) {
                throw new EccezioneSalvataggioNonValido("Versione del salvataggio non supportata.");
            }
            creaTabelle(sql);
            sql.execute("PRAGMA user_version = " + VERSIONE);
        }
    }

    private int leggiVersione(Statement sql) throws SQLException {
        try (var risultato = sql.executeQuery("PRAGMA user_version")) {
            risultato.next();
            return risultato.getInt(1);
        }
    }

    private void creaTabelle(Statement sql) throws SQLException {
        sql.execute("""
                CREATE TABLE partita (
                    id INTEGER PRIMARY KEY CHECK (id = 1),
                    stanza TEXT NOT NULL, turno INTEGER NOT NULL CHECK (turno >= 0)
                ) STRICT
                """);
        sql.execute("""
                CREATE TABLE giocatore (
                    id INTEGER PRIMARY KEY REFERENCES partita(id) ON DELETE CASCADE,
                    x INTEGER NOT NULL, y INTEGER NOT NULL,
                    salute INTEGER NOT NULL CHECK (salute > 0),
                    esperienza INTEGER NOT NULL CHECK (esperienza >= 0),
                    carica INTEGER NOT NULL CHECK (carica >= 0),
                    accesa INTEGER NOT NULL CHECK (accesa IN (0, 1))
                ) STRICT
                """);
        sql.execute("""
                CREATE TABLE inventario (
                    partita_id INTEGER NOT NULL DEFAULT 1 REFERENCES partita(id) ON DELETE CASCADE,
                    ordine INTEGER PRIMARY KEY, tipo TEXT NOT NULL
                ) STRICT
                """);
        sql.execute("""
                CREATE TABLE oggetti (
                    partita_id INTEGER NOT NULL DEFAULT 1 REFERENCES partita(id) ON DELETE CASCADE,
                    stanza TEXT NOT NULL, x INTEGER NOT NULL, y INTEGER NOT NULL,
                    tipo TEXT NOT NULL, PRIMARY KEY (stanza, x, y)
                ) STRICT
                """);
        sql.execute("""
                CREATE TABLE nemici (
                    partita_id INTEGER NOT NULL DEFAULT 1 REFERENCES partita(id) ON DELETE CASCADE,
                    ordine INTEGER PRIMARY KEY, stanza TEXT NOT NULL,
                    x INTEGER NOT NULL, y INTEGER NOT NULL, tipo TEXT NOT NULL,
                    salute INTEGER NOT NULL CHECK (salute > 0),
                    UNIQUE (stanza, x, y)
                ) STRICT
                """);
    }
}
