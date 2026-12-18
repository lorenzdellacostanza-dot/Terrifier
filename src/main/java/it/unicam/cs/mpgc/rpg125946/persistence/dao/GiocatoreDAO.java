package it.unicam.cs.mpgc.rpg125946.persistence.dao;

import it.unicam.cs.mpgc.rpg125946.exception.EccezioneSalvataggioNonValido;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import it.unicam.cs.mpgc.rpg125946.persistence.DatiSalvataggio.Eroe;

import java.sql.Connection;
import java.sql.SQLException;

public final class GiocatoreDAO {
    public void salva(Connection connessione, Eroe eroe) throws SQLException {
        String sql = """
                INSERT INTO giocatore (id, x, y, salute, esperienza, carica, accesa)
                VALUES (1, ?, ?, ?, ?, ?, ?)
                """;
        try (var comando = connessione.prepareStatement(sql)) {
            comando.setInt(1, eroe.posizione().x());
            comando.setInt(2, eroe.posizione().y());
            comando.setInt(3, eroe.salute());
            comando.setInt(4, eroe.esperienza());
            comando.setInt(5, eroe.carica());
            comando.setBoolean(6, eroe.accesa());
            comando.executeUpdate();
        }
    }

    public Eroe carica(Connection connessione) throws SQLException {
        String sql = "SELECT x, y, salute, esperienza, carica, accesa FROM giocatore WHERE id = 1";
        try (var comando = connessione.prepareStatement(sql);
             var riga = comando.executeQuery()) {
            if (!riga.next()) {
                throw new EccezioneSalvataggioNonValido("Giocatore mancante nel salvataggio.");
            }
            return new Eroe(new Posizione(riga.getInt("x"), riga.getInt("y")),
                    riga.getInt("salute"), riga.getInt("esperienza"),
                    riga.getInt("carica"), riga.getBoolean("accesa"));
        }
    }
}
