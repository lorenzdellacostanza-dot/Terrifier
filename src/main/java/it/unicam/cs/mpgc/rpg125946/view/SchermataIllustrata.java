package it.unicam.cs.mpgc.rpg125946.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Objects;

/** Un fondale a tutta finestra con i comandi sul lato in ombra. */
abstract class SchermataIllustrata extends StackPane {
    protected final VBox colonna = new VBox(16);

    SchermataIllustrata(String fondale) {
        var copertura = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO,
                false, false, false, true);
        setBackground(new Background(new BackgroundImage(immagine(fondale), BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, copertura)));
        setAlignment(Pos.CENTER_LEFT);
        colonna.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        colonna.translateXProperty().bind(widthProperty().multiply(0.068));
        getChildren().add(colonna);
    }

    protected final Image immagine(String nome) {
        var risorsa = Objects.requireNonNull(getClass().getResource("/arte/" + nome + ".png"), nome);
        return new Image(risorsa.toExternalForm());
    }

    protected final Button pulsante(String testo, String simbolo, Runnable azione) {
        var icona = new Region();
        icona.getStyleClass().addAll("simbolo", simbolo);
        var pulsante = new Button(testo, icona);
        pulsante.getStyleClass().add("comando-menu");
        pulsante.setOnAction(evento -> azione.run());
        return pulsante;
    }
}
