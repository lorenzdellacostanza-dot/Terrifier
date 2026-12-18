package it.unicam.cs.mpgc.rpg125946.model.strategy;

import it.unicam.cs.mpgc.rpg125946.model.map.Direzione;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;

public final class StrategiaPattugliamento implements StrategiaNemico {
    @Override
    public Posizione prossimoPasso(ContestoTurno contesto) {
        Direzione[] direzioni = Direzione.values();
        int iniziale = contesto.turno() % direzioni.length;
        for (int i = 0; i < direzioni.length; i++) {
            Direzione direzione = direzioni[(iniziale + i) % direzioni.length];
            Posizione passo = contesto.origine().sposta(direzione);
            if (contesto.passoValido(passo)) {
                return passo;
            }
        }
        return contesto.origine();
    }
}
