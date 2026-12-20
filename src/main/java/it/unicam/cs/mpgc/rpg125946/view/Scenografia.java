package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione.Mappa;
import it.unicam.cs.mpgc.rpg125946.model.game.FabbricaPartita;
import it.unicam.cs.mpgc.rpg125946.model.map.Casella;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import javafx.scene.image.Image;

import static it.unicam.cs.mpgc.rpg125946.view.Atlante.*;

final class Scenografia {
    private Scenografia() {}

    static Image tessera(Mappa mappa, Posizione p, Casella casella) {
        return switch (casella.tipo()) {
            case PORTA -> PORTA;
            case USCITA -> USCITA;
            case PAVIMENTO -> pavimento(mappa, p);
            case MURO -> parete(mappa, p);
        };
    }

    private static Image pavimento(Mappa mappa, Posizione p) {
        if (p.y() == mappa.altezza() / 2 && (p.x() == 1 || p.x() == mappa.larghezza() - 2)) {
            return GRATA;
        }
        if (mappa.stanza().equals(FabbricaPartita.OFFICINA) && p.y() == mappa.altezza() / 2) {
            return LAMIERA;
        }
        return (p.x() + 2 * p.y()) % 3 == 0 ? LASTRA_UMIDA : LASTRA;
    }

    private static Image parete(Mappa mappa, Posizione p) {
        int dalLato = Math.min(p.x(), mappa.larghezza() - 1 - p.x());
        int dalBordo = Math.min(p.y(), mappa.altezza() - 1 - p.y());
        if (dalBordo == 0) {
            return switch (dalLato) {
                case 0 -> PANNELLO;
                case 2 -> p.y() == 0 ? ALLARME : VENTOLA;
                case 5 -> BARRIERA;
                default -> CONDOTTO;
            };
        }
        if (dalLato == 0) {
            return switch (dalBordo) {
                case 1 -> TUBI;
                case 3 -> BARRIERA;
                default -> NEON;
            };
        }
        return switch (mappa.stanza()) {
            case FabbricaPartita.ARCHIVIO -> SCAFFALE;
            case FabbricaPartita.OFFICINA -> dalBordo == 2 ? VALVOLA : TUBI;
            default -> dalBordo == 2 ? CASSE : PANNELLO;
        };
    }
}
