package it.unicam.cs.mpgc.rpg125946.model.characters;

import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;

import java.util.Objects;

public abstract class Personaggio {
    private final String nome;
    private final Salute salute;
    private final Statistiche base;
    private Posizione posizione;

    protected Personaggio(String nome, Posizione posizione, Salute salute, Statistiche base) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome del personaggio mancante");
        }
        this.nome = nome;
        this.posizione = Objects.requireNonNull(posizione);
        this.salute = Objects.requireNonNull(salute);
        this.base = Objects.requireNonNull(base);
    }

    public final String nome() {
        return nome;
    }

    public final Posizione posizione() {
        return posizione;
    }

    public final void spostaIn(Posizione destinazione) {
        posizione = Objects.requireNonNull(destinazione);
    }

    public Statistiche statistiche() {
        return base;
    }

    protected final Salute salute() {
        return salute;
    }

    public final int puntiSalute() {
        return salute.attuale();
    }

    public final int saluteMassima() {
        return salute.massima();
    }

    public final boolean inVita() {
        return salute.inVita();
    }

    public final int subisciDanno(int danno) {
        return salute.subisciDanno(danno);
    }
}
