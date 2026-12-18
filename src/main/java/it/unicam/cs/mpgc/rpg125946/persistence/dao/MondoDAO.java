package it.unicam.cs.mpgc.rpg125946.persistence.dao;

import it.unicam.cs.mpgc.rpg125946.model.items.TipoOggetto;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import it.unicam.cs.mpgc.rpg125946.persistence.DatiSalvataggio.OggettoATerra;
import it.unicam.cs.mpgc.rpg125946.persistence.DatiSalvataggio.Progresso;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public final class MondoDAO {
    public void salva(Connection connessione, Progresso mondo) throws SQLException {
        // La cancellazione a cascata interessa solo le righe della partita sostituita.
        try (var elimina = connessione.prepareStatement("DELETE FROM partita WHERE id = 1")) {
            elimina.executeUpdate();
        }
        String sql = "INSERT INTO partita (id, stanza, turno) VALUES (1, ?, ?)";
        try (var comando = connessione.prepareStatement(sql)) {
            comando.setString(1, mondo.stanza());
            comando.setInt(2, mondo.turno());
            comando.executeUpdate();
        }
        salvaOggetti(connessione, mondo.oggetti());
    }

    private void salvaOggetti(Connection connessione, Set<OggettoATerra> oggetti) throws SQLException {
        String sql = "INSERT INTO oggetti (stanza, x, y, tipo) VALUES (?, ?, ?, ?)";
        try (var comando = connessione.prepareStatement(sql)) {
            for (var oggetto : oggetti) {
                comando.setString(1, oggetto.stanza());
                comando.setInt(2, oggetto.posizione().x());
                comando.setInt(3, oggetto.posizione().y());
                comando.setString(4, oggetto.tipo().name());
                comando.addBatch();
            }
            comando.executeBatch();
        }
    }

    public Optional<Progresso> carica(Connection connessione) throws SQLException {
        String sql = "SELECT stanza, turno FROM partita WHERE id = 1";
        try (var comando = connessione.prepareStatement(sql);
             var riga = comando.executeQuery()) {
            if (!riga.next()) {
                return Optional.empty();
            }
            return Optional.of(new Progresso(riga.getString("stanza"), riga.getInt("turno"),
                    caricaOggetti(connessione)));
        }
    }

    private Set<OggettoATerra> caricaOggetti(Connection connessione) throws SQLException {
        Set<OggettoATerra> oggetti = new HashSet<>();
        try (var comando = connessione.prepareStatement("SELECT stanza, x, y, tipo FROM oggetti");
             var righe = comando.executeQuery()) {
            while (righe.next()) {
                var posizione = new Posizione(righe.getInt("x"), righe.getInt("y"));
                oggetti.add(new OggettoATerra(righe.getString("stanza"), posizione,
                        TipoOggetto.valueOf(righe.getString("tipo"))));
            }
        }
        return oggetti;
    }
}
