package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;
import it.unicam.cs.mpgc.rpg125946.model.items.Batteria;
import it.unicam.cs.mpgc.rpg125946.model.items.Benda;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Set;
import java.util.function.Consumer;

public final class VistaInventario extends VBox {
    private final Label fusibili = new Label();
    private final HBox circuito = new HBox(2);
    private final Button benda = new Button();
    private final Button batteria = new Button();
    private final Button torcia = new Button();

    public VistaInventario(Consumer<Azione> esegui) {
        super(6);
        getStyleClass().add("pannello");
        fusibili.getStyleClass().add("accento");
        fusibili.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(fusibili, Priority.ALWAYS);
        var riepilogo = new HBox(fusibili, circuito);
        riepilogo.setAlignment(Pos.CENTER_LEFT);
        configura(benda, Atlante.BENDA, new Benda().descrizione(), () -> esegui.accept(Azione.USA_BENDA));
        configura(batteria, Atlante.BATTERIA, new Batteria().descrizione(), () -> esegui.accept(Azione.USA_BATTERIA));
        configura(torcia, Atlante.TORCIA, "Non consuma un turno.", () -> esegui.accept(Azione.TORCIA));
        getChildren().addAll(riepilogo, benda, batteria, torcia);
    }

    public void aggiorna(DatiVisualizzazione dati, Set<Azione> disponibili) {
        var zaino = dati.zaino();
        aggiornaCircuito(zaino);
        benda.setText("[B]   Usa benda  × " + zaino.bende());
        batteria.setText("[R]   Usa batteria  × " + zaino.batterie());
        torcia.setText(dati.indicatori().accesa() ? "[T]   Spegni torcia" : "[T]   Accendi torcia");
        benda.setDisable(!disponibili.contains(Azione.USA_BENDA));
        batteria.setDisable(!disponibili.contains(Azione.USA_BATTERIA));
        torcia.setDisable(!disponibili.contains(Azione.TORCIA));
    }

    private void aggiornaCircuito(DatiVisualizzazione.Zaino zaino) {
        fusibili.setText("FUSIBILI  " + zaino.fusibili() + " / " + zaino.richiesti());
        if (circuito.getChildren().size() != zaino.richiesti()) {
            circuito.getChildren().clear();
            for (int i = 0; i < zaino.richiesti(); i++) {
                circuito.getChildren().add(Atlante.icona(Atlante.FUSIBILE, 23));
            }
        }
        for (int i = 0; i < zaino.richiesti(); i++) {
            circuito.getChildren().get(i).setOpacity(i < zaino.fusibili() ? 1 : 0.26);
        }
    }

    private void configura(Button pulsante, Image icona, String descrizione, Runnable azione) {
        pulsante.setMaxWidth(Double.MAX_VALUE);
        pulsante.setGraphic(Atlante.icona(icona, 27));
        pulsante.getStyleClass().add("oggetto");
        pulsante.setTooltip(new Tooltip(descrizione));
        pulsante.setOnAction(evento -> azione.run());
    }
}
