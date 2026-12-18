package it.unicam.cs.mpgc.rpg125946.model.items;

@FunctionalInterface
public interface Consumabile<T> {
    /** L'inventario rimuove l'oggetto solo quando il suo effetto riesce. */
    boolean usa(T bersaglio);
}
