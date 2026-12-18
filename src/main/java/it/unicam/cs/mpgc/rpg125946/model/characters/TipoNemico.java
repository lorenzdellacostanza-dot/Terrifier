package it.unicam.cs.mpgc.rpg125946.model.characters;

import it.unicam.cs.mpgc.rpg125946.model.strategy.StrategiaGuardia;
import it.unicam.cs.mpgc.rpg125946.model.strategy.StrategiaInseguimento;
import it.unicam.cs.mpgc.rpg125946.model.strategy.StrategiaNemico;
import it.unicam.cs.mpgc.rpg125946.model.strategy.StrategiaPattugliamento;

public enum TipoNemico {
    GUARDIA("Guardia", 12, new Statistiche(5, 2), 60, new StrategiaGuardia()),
    RONDA("Ronda", 9, new Statistiche(4, 1), 40, new StrategiaPattugliamento()),
    CACCIATORE("Cacciatore", 14, new Statistiche(6, 1), 70, new StrategiaInseguimento());

    private final String nome;
    private final int salute;
    private final Statistiche statistiche;
    private final int premio;
    private final StrategiaNemico strategia;

    TipoNemico(String nome, int salute, Statistiche statistiche, int premio, StrategiaNemico strategia) {
        this.nome = nome;
        this.salute = salute;
        this.statistiche = statistiche;
        this.premio = premio;
        this.strategia = strategia;
    }

    public String nome() {
        return nome;
    }

    public int salute() {
        return salute;
    }

    public Statistiche statistiche() {
        return statistiche;
    }

    public int premio() {
        return premio;
    }

    public StrategiaNemico strategia() {
        return strategia;
    }
}
