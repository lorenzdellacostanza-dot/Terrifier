package it.unicam.cs.mpgc.rpg125946.model.characters;

import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import it.unicam.cs.mpgc.rpg125946.model.strategy.ContestoTurno;
import it.unicam.cs.mpgc.rpg125946.model.strategy.StrategiaNemico;

import java.util.Objects;
import java.util.Set;

public final class Nemico extends Personaggio {
    private final TipoNemico tipo;
    private final StrategiaNemico strategia;

    public Nemico(TipoNemico tipo, Posizione posizione) {
        this(tipo, posizione, tipo.salute(), tipo.strategia());
    }

    public Nemico(TipoNemico tipo, Posizione posizione, int salute, StrategiaNemico strategia) {
        super(tipo.nome(), posizione, new Salute(tipo.salute(), salute), tipo.statistiche());
        this.tipo = tipo;
        this.strategia = Objects.requireNonNull(strategia);
    }

    public TipoNemico tipo() {
        return tipo;
    }

    public void avanzaVerso(Posizione obiettivo, int turno, Set<Posizione> libere) {
        var contesto = new ContestoTurno(posizione(), obiettivo, turno, libere);
        Posizione proposta = strategia.prossimoPasso(contesto);
        if (inVita() && contesto.passoValido(proposta)) {
            spostaIn(proposta);
        }
    }
}
