package it.unicam.cs.mpgc.rpg125946.model.items;

public final class Torcia extends Oggetto {
    public static final int CAPACITA = 40;
    private int carica;
    private boolean accesa;

    public Torcia() {
        this(CAPACITA, true);
    }

    public Torcia(int carica, boolean accesa) {
        super("Torcia", "Aumenta la distanza visibile finché ha carica.");
        if (carica < 0 || carica > CAPACITA || (carica == 0 && accesa)) {
            throw new IllegalArgumentException("Stato della torcia non valido");
        }
        this.carica = carica;
        this.accesa = accesa;
    }

    public int carica() {
        return carica;
    }

    public boolean accesa() {
        return accesa;
    }

    public boolean cambiaStato() {
        if (carica == 0) {
            return false;
        }
        accesa = !accesa;
        return true;
    }

    public void consumaTurno() {
        if (accesa) {
            carica--;
            accesa = carica > 0;
        }
    }

    public boolean ricarica(int unita) {
        if (unita <= 0) {
            throw new IllegalArgumentException("Ricarica non positiva");
        }
        int aggiunta = Math.min(unita, CAPACITA - carica);
        carica += aggiunta;
        return aggiunta > 0;
    }
}
