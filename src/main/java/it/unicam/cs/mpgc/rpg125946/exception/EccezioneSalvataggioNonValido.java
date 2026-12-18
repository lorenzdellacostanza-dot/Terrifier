package it.unicam.cs.mpgc.rpg125946.exception;

public final class EccezioneSalvataggioNonValido extends RuntimeException {
    public EccezioneSalvataggioNonValido(String messaggio) {
        super(messaggio);
    }

    public EccezioneSalvataggioNonValido(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
