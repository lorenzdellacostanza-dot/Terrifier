package it.unicam.cs.mpgc.rpg125946.persistence;

import it.unicam.cs.mpgc.rpg125946.exception.EccezioneSalvataggioNonValido;
import it.unicam.cs.mpgc.rpg125946.model.characters.Giocatore;
import it.unicam.cs.mpgc.rpg125946.model.characters.Nemico;
import it.unicam.cs.mpgc.rpg125946.model.characters.TipoNemico;
import it.unicam.cs.mpgc.rpg125946.model.game.FabbricaPartita;
import it.unicam.cs.mpgc.rpg125946.model.game.Partita;
import it.unicam.cs.mpgc.rpg125946.model.items.Inventario;
import it.unicam.cs.mpgc.rpg125946.model.items.TipoOggetto;
import it.unicam.cs.mpgc.rpg125946.model.items.Torcia;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import it.unicam.cs.mpgc.rpg125946.model.map.Stanza;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record DatiSalvataggio(Progresso mondo, Eroe giocatore, List<TipoOggetto> inventario,
                              List<Avversario> nemici) {
    public record Eroe(Posizione posizione, int salute, int esperienza, int carica, boolean accesa) {}

    public record Avversario(String stanza, Posizione posizione, TipoNemico tipo, int salute) {}

    public record OggettoATerra(String stanza, Posizione posizione, TipoOggetto tipo) {}

    public record Progresso(String stanza, int turno, Set<OggettoATerra> oggetti) {
        public Progresso {
            oggetti = Set.copyOf(oggetti);
        }
    }

    public DatiSalvataggio {
        Objects.requireNonNull(mondo);
        Objects.requireNonNull(giocatore);
        inventario = List.copyOf(inventario);
        nemici = List.copyOf(nemici);
        long raccolti = inventario.stream().filter(tipo -> tipo == TipoOggetto.FUSIBILE).count();
        long rimasti = mondo.oggetti().stream().filter(o -> o.tipo() == TipoOggetto.FUSIBILE).count();
        if (raccolti + rimasti != FabbricaPartita.FUSIBILI_RICHIESTI) {
            throw new EccezioneSalvataggioNonValido("Numero di fusibili incoerente.");
        }
    }

    public static DatiSalvataggio da(Partita partita) {
        if (partita.stato().conclusa()) {
            throw new EccezioneSalvataggioNonValido("La partita è già terminata.");
        }
        var g = partita.giocatore();
        var eroe = new Eroe(g.posizione(), g.puntiSalute(), g.esperienza().punti(),
                g.torcia().carica(), g.torcia().accesa());
        var inventario = g.inventario().contenuto().stream().map(TipoOggetto::di).toList();
        List<Avversario> nemici = new ArrayList<>();
        Set<OggettoATerra> oggetti = new HashSet<>();
        var stanze = partita.mondo().stanze().stream().sorted(Comparator.comparing(Stanza::nome)).toList();
        for (Stanza stanza : stanze) {
            stanza.oggetti().forEach((p, o) -> oggetti.add(new OggettoATerra(stanza.nome(), p, TipoOggetto.di(o))));
            for (Nemico nemico : stanza.nemiciVivi()) {
                nemici.add(new Avversario(stanza.nome(), nemico.posizione(), nemico.tipo(), nemico.puntiSalute()));
            }
        }
        var progresso = new Progresso(partita.mondo().corrente().nome(), partita.turno(), oggetti);
        return new DatiSalvataggio(progresso, eroe, inventario, nemici);
    }

    public Partita ripristina(FabbricaPartita fabbrica) {
        try {
            var mappa = fabbrica.mondoVuoto(mondo.stanza());
            for (var o : mondo.oggetti()) {
                mappa.stanza(o.stanza()).posa(o.posizione(), o.tipo().crea());
            }
            for (var n : nemici) {
                var nemico = new Nemico(n.tipo(), n.posizione(), n.salute(), n.tipo().strategia());
                mappa.stanza(n.stanza()).aggiungiNemico(nemico);
            }
            if (mappa.corrente().oggetti().containsKey(giocatore.posizione())) {
                throw new EccezioneSalvataggioNonValido("Oggetto non raccolto sotto il giocatore.");
            }
            return fabbrica.crea(mappa, ripristinaGiocatore(), mondo.turno());
        } catch (IllegalArgumentException e) {
            throw new EccezioneSalvataggioNonValido("Dati incompatibili con la partita.", e);
        }
    }

    private Giocatore ripristinaGiocatore() {
        var zaino = new Inventario();
        inventario.forEach(tipo -> zaino.aggiungi(tipo.crea()));
        var torcia = new Torcia(giocatore.carica(), giocatore.accesa());
        return new Giocatore(giocatore.posizione(), giocatore.salute(), giocatore.esperienza(), zaino, torcia);
    }
}
