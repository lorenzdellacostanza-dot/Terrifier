package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.characters.TipoNemico;
import it.unicam.cs.mpgc.rpg125946.model.items.TipoOggetto;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;

import java.util.Objects;

/** Le due tavole hanno quattro colonne. Ogni ritaglio viene preparato una sola volta. */
final class Atlante {
    private static final int LATO = 128;
    private static final Image PEDINE = carica("pedine");
    private static final Image AMBIENTE = carica("ambiente");

    static final Image GIOCATORE = ritaglia(PEDINE, 0, 0);
    private static final Image GUARDIA = ritaglia(PEDINE, 1, 0);
    private static final Image RONDA = ritaglia(PEDINE, 2, 0);
    private static final Image CACCIATORE = ritaglia(PEDINE, 3, 0);
    static final Image BENDA = ritaglia(PEDINE, 0, 1);
    static final Image BATTERIA = ritaglia(PEDINE, 1, 1);
    static final Image FUSIBILE = ritaglia(PEDINE, 2, 1);
    static final Image TORCIA = ritaglia(PEDINE, 3, 1);

    static final Image LASTRA = ritaglia(AMBIENTE, 0, 0);
    static final Image LASTRA_UMIDA = ritaglia(AMBIENTE, 1, 0);
    static final Image GRATA = ritaglia(AMBIENTE, 2, 0);
    static final Image LAMIERA = ritaglia(AMBIENTE, 3, 0);
    static final Image PANNELLO = ritaglia(AMBIENTE, 0, 1);
    static final Image CONDOTTO = ritaglia(AMBIENTE, 1, 1);
    static final Image ALLARME = ritaglia(AMBIENTE, 2, 1);
    static final Image VENTOLA = ritaglia(AMBIENTE, 3, 1);
    static final Image BARRIERA = ritaglia(AMBIENTE, 0, 2);
    static final Image SCAFFALE = ritaglia(AMBIENTE, 1, 2);
    static final Image CASSE = ritaglia(AMBIENTE, 2, 2);
    static final Image TUBI = ritaglia(AMBIENTE, 3, 2);
    static final Image PORTA = ritaglia(AMBIENTE, 0, 3);
    static final Image USCITA = ritaglia(AMBIENTE, 1, 3);
    static final Image NEON = ritaglia(AMBIENTE, 2, 3);
    static final Image VALVOLA = ritaglia(AMBIENTE, 3, 3);

    private Atlante() {}

    static Image nemico(TipoNemico tipo) {
        return switch (tipo) {
            case GUARDIA -> GUARDIA;
            case RONDA -> RONDA;
            case CACCIATORE -> CACCIATORE;
        };
    }

    static Image oggetto(TipoOggetto tipo) {
        return switch (tipo) {
            case FUSIBILE -> FUSIBILE;
            case BENDA -> BENDA;
            case BATTERIA -> BATTERIA;
        };
    }

    static ImageView icona(Image immagine, double lato) {
        var vista = new ImageView(immagine);
        vista.setFitWidth(lato);
        vista.setPreserveRatio(true);
        return vista;
    }

    private static Image carica(String nome) {
        var risorsa = Objects.requireNonNull(Atlante.class.getResource("/arte/" + nome + ".png"), nome);
        return new Image(risorsa.toExternalForm(), 4 * LATO, 0, true, true);
    }

    private static Image ritaglia(Image tavola, int colonna, int riga) {
        return new WritableImage(tavola.getPixelReader(), colonna * LATO, riga * LATO, LATO, LATO);
    }
}
