package it.unicam.cs.mpgc.rpg125946.model.characters;

public final class Salute {
    private final int massima;
    private int attuale;

    public Salute(int massima) {
        this(massima, massima);
    }

    public Salute(int massima, int attuale) {
        if (massima <= 0 || attuale < 0 || attuale > massima) {
            throw new IllegalArgumentException("Punti salute non validi");
        }
        this.massima = massima;
        this.attuale = attuale;
    }

    public int massima() {
        return massima;
    }

    public int attuale() {
        return attuale;
    }

    public boolean inVita() {
        return attuale > 0;
    }

    /** Restituisce i punti effettivamente persi. */
    public int subisciDanno(int punti) {
        verificaPunti(punti);
        int danno = Math.min(attuale, punti);
        attuale -= danno;
        return danno;
    }

    public int cura(int punti) {
        verificaPunti(punti);
        if (!inVita()) {
            return 0;
        }
        int recuperati = Math.min(massima - attuale, punti);
        attuale += recuperati;
        return recuperati;
    }

    private static void verificaPunti(int punti) {
        if (punti < 0) {
            throw new IllegalArgumentException("I punti non possono essere negativi");
        }
    }
}
