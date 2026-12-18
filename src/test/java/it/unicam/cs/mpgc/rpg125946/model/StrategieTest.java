package it.unicam.cs.mpgc.rpg125946.model;

import it.unicam.cs.mpgc.rpg125946.model.characters.Nemico;
import it.unicam.cs.mpgc.rpg125946.model.characters.TipoNemico;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import it.unicam.cs.mpgc.rpg125946.model.strategy.ContestoTurno;
import it.unicam.cs.mpgc.rpg125946.model.strategy.StrategiaGuardia;
import it.unicam.cs.mpgc.rpg125946.model.strategy.StrategiaInseguimento;
import it.unicam.cs.mpgc.rpg125946.model.strategy.StrategiaPattugliamento;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StrategieTest {
    private final Posizione origine = new Posizione(0, 0);
    private final Posizione obiettivo = new Posizione(2, 0);
    private final Posizione sud = new Posizione(0, 1);

    @Test
    void inseguimentoAggiraUnMuroAncheAllontanandosi() {
        var libere = Set.of(sud, new Posizione(1, 1), new Posizione(2, 1));
        var contesto = new ContestoTurno(origine, obiettivo, 1, libere);
        assertEquals(sud, new StrategiaInseguimento().prossimoPasso(contesto));
    }

    @Test
    void seIlGiocatoreNonERaggiungibileIlCacciatoreAspetta() {
        var contesto = new ContestoTurno(origine, obiettivo, 0, Set.of(sud));
        assertEquals(origine, new StrategiaInseguimento().prossimoPasso(contesto));
    }

    @Test
    void guardiaRestaFermaERondaSceglieUnPassoLibero() {
        var contesto = new ContestoTurno(origine, obiettivo, 0, Set.of(sud));
        assertEquals(origine, new StrategiaGuardia().prossimoPasso(contesto));
        assertEquals(sud, new StrategiaPattugliamento().prossimoPasso(contesto));
    }

    @Test
    void strategiaEsternaNonPuoTeletrasportareUnNemico() {
        var nemico = new Nemico(TipoNemico.RONDA, origine, 5, turno -> obiettivo);
        nemico.avanzaVerso(obiettivo, 0, Set.of(obiettivo));
        assertEquals(origine, nemico.posizione());
    }
}
