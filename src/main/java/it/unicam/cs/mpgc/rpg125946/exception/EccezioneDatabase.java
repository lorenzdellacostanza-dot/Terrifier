package it.unicam.cs.mpgc.rpg125946.exception;

public final class EccezioneDatabase extends RuntimeException {
    public EccezioneDatabase(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
