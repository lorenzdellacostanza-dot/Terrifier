package it.unicam.cs.mpgc.rpg125946.model.game;

import it.unicam.cs.mpgc.rpg125946.model.characters.Giocatore;
import it.unicam.cs.mpgc.rpg125946.model.characters.Statistiche;
import it.unicam.cs.mpgc.rpg125946.model.characters.TipoNemico;
import it.unicam.cs.mpgc.rpg125946.model.items.Batteria;
import it.unicam.cs.mpgc.rpg125946.model.items.Benda;
import it.unicam.cs.mpgc.rpg125946.model.items.Fusibile;
import it.unicam.cs.mpgc.rpg125946.model.items.TipoOggetto;
import it.unicam.cs.mpgc.rpg125946.model.map.Casella;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import it.unicam.cs.mpgc.rpg125946.model.map.Stanza;
import it.unicam.cs.mpgc.rpg125946.model.map.Visibilita;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record DatiVisualizzazione(Mappa mappa, Indicatori indicatori, Zaino zaino,
                                  int turno, StatoPartita stato, List<String> eventi) {
    public DatiVisualizzazione {
        eventi = List.copyOf(eventi);
    }

    public record Avversario(TipoNemico tipo, int salute) {}

    public record Mappa(String stanza, int larghezza, int altezza, Posizione giocatore,
                        Map<Posizione, Casella> griglia, Set<Posizione> visibili,
                        Map<Posizione, TipoOggetto> oggetti, Map<Posizione, Avversario> nemici) {
        public Mappa {
            griglia = Map.copyOf(griglia);
            visibili = Set.copyOf(visibili);
            oggetti = Map.copyOf(oggetti);
            nemici = Map.copyOf(nemici);
        }
    }

    public record Indicatori(int salute, int massima, Statistiche statistiche, int livello,
                             int esperienza, int alProssimoLivello, int carica, boolean accesa) {}

    public record Zaino(int bende, int batterie, int fusibili, int richiesti) {}

    public static DatiVisualizzazione da(Partita partita, Visibilita visibilita) {
        Giocatore g = partita.giocatore();
        var esperienza = g.esperienza();
        var indicatori = new Indicatori(g.puntiSalute(), g.saluteMassima(), g.statistiche(),
                esperienza.livello(), esperienza.punti(), esperienza.alProssimoLivello(),
                g.torcia().carica(), g.torcia().accesa());
        var inventario = g.inventario();
        var zaino = new Zaino(inventario.quantita(Benda.class), inventario.quantita(Batteria.class),
                inventario.quantita(Fusibile.class), partita.fusibiliRichiesti());
        var mappa = creaMappa(partita.mondo().corrente(), g, visibilita);
        return new DatiVisualizzazione(mappa, indicatori, zaino, partita.turno(), partita.stato(), partita.eventi());
    }

    private static Mappa creaMappa(Stanza stanza, Giocatore giocatore, Visibilita visibilita) {
        var visibili = visibilita.visibili(stanza, giocatore.posizione(), giocatore.torcia().accesa());
        Map<Posizione, TipoOggetto> oggetti = new HashMap<>();
        stanza.oggetti().forEach((posizione, oggetto) -> {
            if (visibili.contains(posizione)) {
                oggetti.put(posizione, TipoOggetto.di(oggetto));
            }
        });
        Map<Posizione, Avversario> nemici = new HashMap<>();
        for (var nemico : stanza.nemiciVivi()) {
            if (visibili.contains(nemico.posizione())) {
                nemici.put(nemico.posizione(), new Avversario(nemico.tipo(), nemico.puntiSalute()));
            }
        }
        return new Mappa(stanza.nome(), stanza.larghezza(), stanza.altezza(), giocatore.posizione(),
                stanza.griglia(), visibili, oggetti, nemici);
    }
}
