package it.unicam.cs.mpgc.rpg125946.model.items;

import java.util.Objects;

public abstract class Oggetto {
    private final String nome;
    private final String descrizione;

    protected Oggetto(String nome, String descrizione) {
        this.nome = Objects.requireNonNull(nome);
        this.descrizione = Objects.requireNonNull(descrizione);
        if (nome.isBlank() || descrizione.isBlank()) {
            throw new IllegalArgumentException("Oggetto senza nome o descrizione");
        }
    }

    public final String nome() {
        return nome;
    }

    public final String descrizione() {
        return descrizione;
    }
}
