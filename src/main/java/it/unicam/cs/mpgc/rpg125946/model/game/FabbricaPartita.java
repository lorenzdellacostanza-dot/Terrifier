package it.unicam.cs.mpgc.rpg125946.model.game;

import it.unicam.cs.mpgc.rpg125946.model.characters.Giocatore;
import it.unicam.cs.mpgc.rpg125946.model.characters.Nemico;
import it.unicam.cs.mpgc.rpg125946.model.characters.TipoNemico;
import it.unicam.cs.mpgc.rpg125946.model.combat.CalcolatoreDanno;
import it.unicam.cs.mpgc.rpg125946.model.combat.SistemaCombattimento;
import it.unicam.cs.mpgc.rpg125946.model.items.Batteria;
import it.unicam.cs.mpgc.rpg125946.model.items.Benda;
import it.unicam.cs.mpgc.rpg125946.model.items.Fusibile;
import it.unicam.cs.mpgc.rpg125946.model.map.Casella;
import it.unicam.cs.mpgc.rpg125946.model.map.Mondo;
import it.unicam.cs.mpgc.rpg125946.model.map.Porta;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import it.unicam.cs.mpgc.rpg125946.model.map.Stanza;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class FabbricaPartita {
    public static final String ATRIO = "Atrio";
    public static final String ARCHIVIO = "Archivio";
    public static final String OFFICINA = "Officina";
    public static final int FUSIBILI_RICHIESTI = 3;

    private static final int LARGHEZZA = 13;
    private static final int ALTEZZA = 9;
    private static final Posizione OVEST = new Posizione(0, 4);
    private static final Posizione EST = new Posizione(LARGHEZZA - 1, 4);
    private final CalcolatoreDanno danno;

    public FabbricaPartita(CalcolatoreDanno danno) {
        this.danno = Objects.requireNonNull(danno);
    }

    public Partita nuova() {
        Mondo mondo = mondoVuoto(ATRIO);
        popolaAtrio(mondo.stanza(ATRIO));
        popolaArchivio(mondo.stanza(ARCHIVIO));
        popolaOfficina(mondo.stanza(OFFICINA));
        Giocatore giocatore = new Giocatore(new Posizione(6, 6));
        giocatore.inventario().aggiungi(new Benda());
        return crea(mondo, giocatore, 0);
    }

    public Partita crea(Mondo mondo, Giocatore giocatore, int turno) {
        var turni = new GestoreTurni(new SistemaCombattimento(danno), turno);
        return new Partita(mondo, giocatore, turni, FUSIBILI_RICHIESTI);
    }

    /** Geometria condivisa da nuova partita e ripristino, senza entità dinamiche. */
    public Mondo mondoVuoto(String iniziale) {
        return new Mondo(List.of(atrio(), archivio(), officina()), iniziale);
    }

    private Stanza atrio() {
        var pianta = perimetro();
        pianta.put(OVEST, Casella.passaggio(new Porta(ARCHIVIO, EST)));
        pianta.put(EST, Casella.passaggio(new Porta(OFFICINA, OVEST)));
        pianta.put(new Posizione(6, 0), Casella.USCITA);
        for (int y : List.of(2, 3, 5, 6)) {
            pianta.put(new Posizione(3, y), Casella.MURO);
            pianta.put(new Posizione(9, y), Casella.MURO);
        }
        return new Stanza(ATRIO, LARGHEZZA, ALTEZZA, pianta);
    }

    private Stanza archivio() {
        var pianta = perimetro();
        pianta.put(EST, Casella.passaggio(new Porta(ATRIO, OVEST)));
        for (int x = 4; x <= 8; x++) {
            pianta.put(new Posizione(x, 3), Casella.MURO);
            pianta.put(new Posizione(x, 5), Casella.MURO);
        }
        return new Stanza(ARCHIVIO, LARGHEZZA, ALTEZZA, pianta);
    }

    private Stanza officina() {
        var pianta = perimetro();
        pianta.put(OVEST, Casella.passaggio(new Porta(ATRIO, EST)));
        for (int y = 1; y < ALTEZZA - 1; y++) {
            if (y != OVEST.y()) {
                pianta.put(new Posizione(6, y), Casella.MURO);
            }
        }
        return new Stanza(OFFICINA, LARGHEZZA, ALTEZZA, pianta);
    }

    private Map<Posizione, Casella> perimetro() {
        Map<Posizione, Casella> pianta = new HashMap<>();
        for (int x = 0; x < LARGHEZZA; x++) {
            pianta.put(new Posizione(x, 0), Casella.MURO);
            pianta.put(new Posizione(x, ALTEZZA - 1), Casella.MURO);
        }
        for (int y = 0; y < ALTEZZA; y++) {
            pianta.put(new Posizione(0, y), Casella.MURO);
            pianta.put(new Posizione(LARGHEZZA - 1, y), Casella.MURO);
        }
        return pianta;
    }

    private void popolaAtrio(Stanza stanza) {
        stanza.posa(new Posizione(6, 3), new Fusibile());
        stanza.posa(new Posizione(2, 6), new Benda());
        stanza.posa(new Posizione(10, 2), new Batteria());
        stanza.aggiungiNemico(new Nemico(TipoNemico.GUARDIA, new Posizione(5, 3)));
    }

    private void popolaArchivio(Stanza stanza) {
        stanza.posa(new Posizione(2, 2), new Fusibile());
        stanza.posa(new Posizione(10, 4), new Batteria());
        stanza.posa(new Posizione(5, 2), new Benda());
        stanza.aggiungiNemico(new Nemico(TipoNemico.CACCIATORE, new Posizione(3, 5)));
    }

    private void popolaOfficina(Stanza stanza) {
        stanza.posa(new Posizione(10, 6), new Fusibile());
        stanza.posa(new Posizione(3, 2), new Batteria());
        stanza.posa(new Posizione(8, 4), new Benda());
        stanza.aggiungiNemico(new Nemico(TipoNemico.RONDA, new Posizione(5, 4)));
        stanza.aggiungiNemico(new Nemico(TipoNemico.GUARDIA, new Posizione(10, 5)));
    }
}
