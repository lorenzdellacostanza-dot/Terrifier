package it.unicam.cs.mpgc.rpg125946.model.characters;

public record Statistiche(int attacco, int difesa) {
    public Statistiche {
        if (attacco < 1 || difesa < 0) {
            throw new IllegalArgumentException("Attacco o difesa non validi");
        }
    }

    public Statistiche perLivello(int livello) {
        if (livello < 1) {
            throw new IllegalArgumentException("Il livello parte da uno");
        }
        int bonus = livello - 1;
        return new Statistiche(Math.addExact(attacco, bonus), Math.addExact(difesa, bonus / 2));
    }
}
