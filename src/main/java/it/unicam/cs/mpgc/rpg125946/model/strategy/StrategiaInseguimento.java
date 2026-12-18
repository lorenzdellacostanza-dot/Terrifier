package it.unicam.cs.mpgc.rpg125946.model.strategy;

import it.unicam.cs.mpgc.rpg125946.model.map.Direzione;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

public final class StrategiaInseguimento implements StrategiaNemico {
    @Override
    public Posizione prossimoPasso(ContestoTurno contesto) {
        // La visita in ampiezza memorizza solo il primo passo di ogni percorso.
        var coda = new ArrayDeque<Posizione>();
        Map<Posizione, Posizione> primoPasso = new HashMap<>();
        Posizione origine = contesto.origine();
        primoPasso.put(origine, origine);
        coda.add(origine);

        while (!coda.isEmpty()) {
            Posizione attuale = coda.remove();
            if (attuale.adiacenteA(contesto.obiettivo())) {
                return primoPasso.get(attuale);
            }
            for (Direzione direzione : Direzione.values()) {
                Posizione vicina = attuale.sposta(direzione);
                if (contesto.libere().contains(vicina) && !primoPasso.containsKey(vicina)) {
                    primoPasso.put(vicina, attuale.equals(origine) ? vicina : primoPasso.get(attuale));
                    coda.add(vicina);
                }
            }
        }
        return origine;
    }
}
