package it.unicam.cs.mpgc.rpg125946.persistence.database;

import it.unicam.cs.mpgc.rpg125946.exception.EccezioneDatabase;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class GestoreDatabase {
    private final Path file;

    public GestoreDatabase(Path file) {
        this.file = file.toAbsolutePath().normalize();
    }

    /** Il chiamante è responsabile della chiusura della connessione. */
    public Connection apri() {
        try {
            Files.createDirectories(file.getParent());
            Properties opzioni = new Properties();
            opzioni.setProperty("foreign_keys", "true");
            return DriverManager.getConnection("jdbc:sqlite:" + file, opzioni);
        } catch (IOException | SQLException e) {
            throw new EccezioneDatabase("Impossibile aprire il database dei salvataggi.", e);
        }
    }
}
