package it.unicam.cs.mpgc.rpg125946.model.map;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class Mondo {
    private final Map<String, Stanza> stanze;
    private Stanza corrente;

    public Mondo(Collection<Stanza> stanze, String iniziale) {
        this.stanze = stanze.stream().collect(Collectors.toUnmodifiableMap(Stanza::nome, Function.identity()));
        corrente = stanza(iniziale);
        for (Stanza stanza : stanze) {
            for (Casella casella : stanza.griglia().values()) {
                casella.porta().ifPresent(this::verificaArrivo);
            }
        }
    }

    public Stanza stanza(String nome) {
        Stanza stanza = stanze.get(nome);
        if (stanza == null) {
            throw new IllegalArgumentException("Stanza sconosciuta: " + nome);
        }
        return stanza;
    }

    public Collection<Stanza> stanze() {
        return stanze.values();
    }

    public Stanza corrente() {
        return corrente;
    }

    public Posizione attraversa(Posizione soglia) {
        Porta porta = corrente.casella(soglia).porta()
                .orElseThrow(() -> new IllegalArgumentException("Qui non c’è una porta"));
        corrente = stanza(porta.destinazione());
        return porta.arrivo();
    }

    private void verificaArrivo(Porta porta) {
        Casella arrivo = stanza(porta.destinazione()).casella(porta.arrivo());
        if (arrivo.tipo() != TipoCasella.PORTA) {
            throw new IllegalArgumentException("Il passaggio deve terminare su una porta libera");
        }
    }
}
