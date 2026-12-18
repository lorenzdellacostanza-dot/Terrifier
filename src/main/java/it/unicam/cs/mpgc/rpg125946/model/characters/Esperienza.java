package it.unicam.cs.mpgc.rpg125946.model.characters;

public final class Esperienza {
    public static final int PUNTI_PER_LIVELLO = 100;
    private int punti;

    public Esperienza(int punti) {
        aggiungi(punti);
    }

    public void aggiungi(int quantita) {
        if (quantita < 0) {
            throw new IllegalArgumentException("Esperienza negativa");
        }
        punti = Math.addExact(punti, quantita);
    }

    public int punti() {
        return punti;
    }

    public int livello() {
        return 1 + punti / PUNTI_PER_LIVELLO;
    }

    public int alProssimoLivello() {
        return PUNTI_PER_LIVELLO - punti % PUNTI_PER_LIVELLO;
    }
}
