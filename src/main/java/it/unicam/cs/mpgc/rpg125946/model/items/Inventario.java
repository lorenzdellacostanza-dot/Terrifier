package it.unicam.cs.mpgc.rpg125946.model.items;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Inventario {
    private final List<Oggetto> oggetti = new ArrayList<>();

    public void aggiungi(Oggetto oggetto) {
        oggetti.add(Objects.requireNonNull(oggetto));
    }

    public List<Oggetto> contenuto() {
        return List.copyOf(oggetti);
    }

    public int quantita(Class<? extends Oggetto> tipo) {
        return (int) oggetti.stream().filter(tipo::isInstance).count();
    }

    public <T, O extends Oggetto & Consumabile<T>> boolean usa(Class<O> tipo, T bersaglio) {
        var iteratore = oggetti.iterator();
        while (iteratore.hasNext()) {
            Oggetto oggetto = iteratore.next();
            if (tipo.isInstance(oggetto) && tipo.cast(oggetto).usa(bersaglio)) {
                iteratore.remove();
                return true;
            }
        }
        return false;
    }
}
