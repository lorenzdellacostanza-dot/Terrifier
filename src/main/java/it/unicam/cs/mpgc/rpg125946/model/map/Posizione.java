package it.unicam.cs.mpgc.rpg125946.model.map;

/** Coordinate di griglia. I limiti dipendono dalla stanza. */
public record Posizione(int x, int y) {
    public Posizione sposta(Direzione direzione) {
        return new Posizione(x + direzione.dx(), y + direzione.dy());
    }

    public long distanzaDa(Posizione altra) {
        return Math.abs((long) x - altra.x) + Math.abs((long) y - altra.y);
    }

    public boolean adiacenteA(Posizione altra) {
        return distanzaDa(altra) == 1;
    }
}
