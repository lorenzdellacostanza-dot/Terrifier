package it.unicam.cs.mpgc.rpg125946.view;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public final class VistaMenu extends SchermataIllustrata {
    private final Label messaggio = new Label();

    public VistaMenu(Runnable nuova, Runnable carica, Runnable esci) {
        super("centrale");
        var settore = new Label("CENTRALE ELETTRICA   /   SETTORE 03");
        settore.getStyleClass().add("settore");
        var titolo = new ImageView(immagine("titolo"));
        titolo.setAccessibleText("Terrifier");
        titolo.setPreserveRatio(true);
        titolo.fitWidthProperty().bind(Bindings.min(530, widthProperty().multiply(0.39)));

        var obiettivo = new Label("La centrale è al buio. Trova un fusibile in ogni stanza e torna all’uscita a nord dell’atrio.");
        obiettivo.getStyleClass().add("introduzione");
        obiettivo.setWrapText(true);
        obiettivo.setMaxWidth(350);

        var inizia = pulsante("Nuova partita", "avvia", nuova);
        inizia.getStyleClass().add("primario");
        inizia.setDefaultButton(true);
        var comandi = new VBox(10, inizia, pulsante("Carica partita", "carica", carica),
                pulsante("Esci", "esci", esci));
        VBox.setMargin(comandi, new Insets(16, 0, 0, 0));
        messaggio.setWrapText(true);
        messaggio.setMaxWidth(355);
        messaggio.setMinHeight(44);
        messaggio.getStyleClass().add("accento");
        colonna.setTranslateY(22);
        colonna.getChildren().addAll(settore, titolo, obiettivo, comandi, messaggio);
    }

    public void notifica(String testo) {
        messaggio.setText(testo);
    }
}
