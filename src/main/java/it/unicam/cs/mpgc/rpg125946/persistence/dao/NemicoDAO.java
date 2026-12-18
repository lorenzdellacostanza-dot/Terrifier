package it.unicam.cs.mpgc.rpg125946.persistence.dao;

import it.unicam.cs.mpgc.rpg125946.model.characters.TipoNemico;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import it.unicam.cs.mpgc.rpg125946.persistence.DatiSalvataggio.Avversario;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class NemicoDAO {
    public void salva(Connection connessione, List<Avversario> nemici) throws SQLException {
        String sql = "INSERT INTO nemici (ordine, stanza, x, y, tipo, salute) VALUES (?, ?, ?, ?, ?, ?)";
        try (var comando = connessione.prepareStatement(sql)) {
            for (int i = 0; i < nemici.size(); i++) {
                Avversario nemico = nemici.get(i);
                comando.setInt(1, i);
                comando.setString(2, nemico.stanza());
                comando.setInt(3, nemico.posizione().x());
                comando.setInt(4, nemico.posizione().y());
                comando.setString(5, nemico.tipo().name());
                comando.setInt(6, nemico.salute());
                comando.addBatch();
            }
            comando.executeBatch();
        }
    }

    public List<Avversario> carica(Connection connessione) throws SQLException {
        String sql = "SELECT stanza, x, y, tipo, salute FROM nemici ORDER BY ordine";
        List<Avversario> nemici = new ArrayList<>();
        try (var comando = connessione.prepareStatement(sql);
             var righe = comando.executeQuery()) {
            while (righe.next()) {
                var posizione = new Posizione(righe.getInt("x"), righe.getInt("y"));
                nemici.add(new Avversario(righe.getString("stanza"), posizione,
                        TipoNemico.valueOf(righe.getString("tipo")), righe.getInt("salute")));
            }
        }
        return List.copyOf(nemici);
    }
}
