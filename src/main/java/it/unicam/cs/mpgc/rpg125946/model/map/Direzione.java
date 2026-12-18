package it.unicam.cs.mpgc.rpg125946.model.map;

/** La riga zero si trova in alto nella mappa. */
public enum Direzione {
    NORD(0, -1), EST(1, 0), SUD(0, 1), OVEST(-1, 0);

    private final int dx;
    private final int dy;

    Direzione(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int dx() {
        return dx;
    }

    public int dy() {
        return dy;
    }
}
