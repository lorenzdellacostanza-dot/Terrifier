package it.unicam.cs.mpgc.rpg125946.model.map;

import java.util.Objects;
import java.util.Optional;

public record Casella(TipoCasella tipo, Optional<Porta> porta) {
    public static final Casella PAVIMENTO = new Casella(TipoCasella.PAVIMENTO, Optional.empty());
    public static final Casella MURO = new Casella(TipoCasella.MURO, Optional.empty());
    public static final Casella USCITA = new Casella(TipoCasella.USCITA, Optional.empty());

    public Casella {
        Objects.requireNonNull(tipo);
        Objects.requireNonNull(porta);
        if ((tipo == TipoCasella.PORTA) != porta.isPresent()) {
            throw new IllegalArgumentException("Solo una porta può avere una destinazione");
        }
    }

    public static Casella passaggio(Porta porta) {
        return new Casella(TipoCasella.PORTA, Optional.of(porta));
    }
}
