package it.unicam.cs.mpgc.rpg125946.model.characters;

import it.unicam.cs.mpgc.rpg125946.model.items.Batteria;
import it.unicam.cs.mpgc.rpg125946.model.items.Benda;
import it.unicam.cs.mpgc.rpg125946.model.items.Inventario;
import it.unicam.cs.mpgc.rpg125946.model.items.Torcia;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;

import java.util.Objects;

public final class Giocatore extends Personaggio {
    public static final int SALUTE_INIZIALE = 30;
    private static final Statistiche BASE = new Statistiche(6, 2);

    private final Esperienza esperienza;
    private final Inventario inventario;
    private final Torcia torcia;

    public Giocatore(Posizione posizione) {
        this(posizione, SALUTE_INIZIALE, 0, new Inventario(), new Torcia());
    }

    public Giocatore(Posizione posizione, int salute, int puntiEsperienza,
                     Inventario inventario, Torcia torcia) {
        super("Sopravvissuto", posizione, new Salute(SALUTE_INIZIALE, salute), BASE);
        this.esperienza = new Esperienza(puntiEsperienza);
        this.inventario = Objects.requireNonNull(inventario);
        this.torcia = Objects.requireNonNull(torcia);
    }

    @Override
    public Statistiche statistiche() {
        return super.statistiche().perLivello(esperienza.livello());
    }

    public Esperienza esperienza() {
        return esperienza;
    }

    public Inventario inventario() {
        return inventario;
    }

    public Torcia torcia() {
        return torcia;
    }

    public boolean usaBenda() {
        return inventario.usa(Benda.class, salute());
    }

    public boolean usaBatteria() {
        return inventario.usa(Batteria.class, torcia);
    }
}
