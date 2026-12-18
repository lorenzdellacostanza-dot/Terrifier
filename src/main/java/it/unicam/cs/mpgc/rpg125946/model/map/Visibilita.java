package it.unicam.cs.mpgc.rpg125946.model.map;

import java.util.HashSet;
import java.util.Set;

public final class Visibilita {
    private static final int RAGGIO_AL_BUIO = 2;
    private static final int RAGGIO_CON_TORCIA = 6;

    public Set<Posizione> visibili(Stanza stanza, Posizione origine, boolean torciaAccesa) {
        int raggio = torciaAccesa ? RAGGIO_CON_TORCIA : RAGGIO_AL_BUIO;
        Set<Posizione> risultato = new HashSet<>();
        for (Posizione p : stanza.griglia().keySet()) {
            int dx = p.x() - origine.x();
            int dy = p.y() - origine.y();
            if (dx * dx + dy * dy <= raggio * raggio && lineaLibera(stanza, origine, dx, dy)) {
                risultato.add(p);
            }
        }
        return Set.copyOf(risultato);
    }

    /** Il muro finale è visibile, mentre quello intermedio interrompe il raggio. */
    private boolean lineaLibera(Stanza stanza, Posizione origine, int dx, int dy) {
        int passi = Math.max(Math.abs(dx), Math.abs(dy));
        for (int i = 1; i < passi; i++) {
            int x = origine.x() + Math.round((float) dx * i / passi);
            int y = origine.y() + Math.round((float) dy * i / passi);
            if (!stanza.percorribile(new Posizione(x, y))) {
                return false;
            }
        }
        return true;
    }
}
