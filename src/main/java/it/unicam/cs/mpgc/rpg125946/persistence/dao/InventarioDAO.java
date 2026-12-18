package it.unicam.cs.mpgc.rpg125946.persistence.dao;

import it.unicam.cs.mpgc.rpg125946.model.items.TipoOggetto;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class InventarioDAO {
    public void salva(Connection connessione, List<TipoOggetto> oggetti) throws SQLException {
        String sql = "INSERT INTO inventario (ordine, tipo) VALUES (?, ?)";
        try (var comando = connessione.prepareStatement(sql)) {
            for (int i = 0; i < oggetti.size(); i++) {
                comando.setInt(1, i);
                comando.setString(2, oggetti.get(i).name());
                comando.addBatch();
            }
            comando.executeBatch();
        }
    }

    public List<TipoOggetto> carica(Connection connessione) throws SQLException {
        String sql = "SELECT tipo FROM inventario ORDER BY ordine";
        List<TipoOggetto> oggetti = new ArrayList<>();
        try (var comando = connessione.prepareStatement(sql);
             var righe = comando.executeQuery()) {
            while (righe.next()) {
                oggetti.add(TipoOggetto.valueOf(righe.getString("tipo")));
            }
        }
        return List.copyOf(oggetti);
    }
}
