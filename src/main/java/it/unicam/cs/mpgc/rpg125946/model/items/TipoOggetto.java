package it.unicam.cs.mpgc.rpg125946.model.items;

import java.util.function.Supplier;

/** Codici condivisi da mappa, inventario e salvataggi, indipendenti dal testo mostrato. */
public enum TipoOggetto {
    BENDA(Benda::new), BATTERIA(Batteria::new), FUSIBILE(Fusibile::new);

    private final Supplier<Oggetto> fabbrica;
    private final Class<? extends Oggetto> classe;

    TipoOggetto(Supplier<Oggetto> fabbrica) {
        this.fabbrica = fabbrica;
        this.classe = fabbrica.get().getClass();
    }

    public Oggetto crea() {
        return fabbrica.get();
    }

    public static TipoOggetto di(Oggetto oggetto) {
        for (TipoOggetto tipo : values()) {
            if (tipo.classe.isInstance(oggetto)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Oggetto non registrato: " + oggetto.nome());
    }
}
