package it.unicam.cs.mpgc.rpg125946.model.map;

import it.unicam.cs.mpgc.rpg125946.model.characters.Nemico;
import it.unicam.cs.mpgc.rpg125946.model.items.Oggetto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class Stanza {
    private final String nome;
    private final int larghezza;
    private final int altezza;
    private final Map<Posizione, Casella> griglia;
    private final Map<Posizione, Oggetto> oggetti = new HashMap<>();
    private final List<Nemico> nemici = new ArrayList<>();

    /** Le coordinate non indicate nella pianta sono pavimento. */
    public Stanza(String nome, int larghezza, int altezza, Map<Posizione, Casella> pianta) {
        if (nome == null || nome.isBlank() || larghezza <= 0 || altezza <= 0) {
            throw new IllegalArgumentException("Nome o dimensioni della stanza non validi");
        }
        this.nome = nome;
        this.larghezza = larghezza;
        this.altezza = altezza;
        Map<Posizione, Casella> celle = new HashMap<>();
        for (int y = 0; y < altezza; y++) {
            for (int x = 0; x < larghezza; x++) {
                Posizione posizione = new Posizione(x, y);
                celle.put(posizione, pianta.getOrDefault(posizione, Casella.PAVIMENTO));
            }
        }
        if (!celle.keySet().containsAll(pianta.keySet())) {
            throw new IllegalArgumentException("Casella fuori dalla stanza");
        }
        griglia = Map.copyOf(celle);
    }

    public String nome() {
        return nome;
    }

    public int larghezza() {
        return larghezza;
    }

    public int altezza() {
        return altezza;
    }

    public Map<Posizione, Casella> griglia() {
        return griglia;
    }

    public Casella casella(Posizione posizione) {
        return griglia.getOrDefault(posizione, Casella.MURO);
    }

    public boolean percorribile(Posizione posizione) {
        return casella(posizione).tipo().percorribile();
    }

    public void posa(Posizione posizione, Oggetto oggetto) {
        verificaPavimento(posizione);
        if (oggetti.putIfAbsent(posizione, Objects.requireNonNull(oggetto)) != null) {
            throw new IllegalArgumentException("Casella già occupata da un oggetto");
        }
    }

    public Optional<Oggetto> raccogli(Posizione posizione) {
        return Optional.ofNullable(oggetti.remove(posizione));
    }

    public Map<Posizione, Oggetto> oggetti() {
        return Map.copyOf(oggetti);
    }

    public void aggiungiNemico(Nemico nemico) {
        verificaPavimento(nemico.posizione());
        if (!nemico.inVita() || nemicoIn(nemico.posizione()).isPresent()) {
            throw new IllegalArgumentException("Nemico sconfitto o casella occupata");
        }
        nemici.add(nemico);
    }

    public List<Nemico> nemiciVivi() {
        return nemici.stream().filter(Nemico::inVita).toList();
    }

    public Optional<Nemico> nemicoIn(Posizione posizione) {
        return nemici.stream().filter(Nemico::inVita)
                .filter(nemico -> nemico.posizione().equals(posizione)).findFirst();
    }

    public Set<Posizione> celleLiberePerNemici(Posizione giocatore) {
        Set<Posizione> libere = new HashSet<>();
        griglia.forEach((posizione, casella) -> {
            if (casella.tipo() == TipoCasella.PAVIMENTO) {
                libere.add(posizione);
            }
        });
        libere.remove(giocatore);
        nemiciVivi().forEach(nemico -> libere.remove(nemico.posizione()));
        return libere;
    }

    private void verificaPavimento(Posizione posizione) {
        if (casella(posizione).tipo() != TipoCasella.PAVIMENTO) {
            throw new IllegalArgumentException("È richiesta una casella di pavimento");
        }
    }
}
