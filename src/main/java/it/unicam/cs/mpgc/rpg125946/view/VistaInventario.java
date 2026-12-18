package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;
import it.unicam.cs.mpgc.rpg125946.model.items.Batteria;
import it.unicam.cs.mpgc.rpg125946.model.items.Benda;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;

import java.util.Set;
import java.util.function.Consumer;

public final class VistaInventario extends VBox {
    private final Label fusibili = new Label();
    private final Button benda = new Button();
    private final Button batteria = new Button();
    private final Button torcia = new Button();

    public VistaInventario(Consumer<Azione> esegui) {
        super(8);
        getStyleClass().add("pannello");
        fusibili.getStyleClass().add("accento");
        configura(benda, new Benda().descrizione(), () -> esegui.accept(Azione.USA_BENDA));
        configura(batteria, new Batteria().descrizione(), () -> esegui.accept(Azione.USA_BATTERIA));
        configura(torcia, "Non consuma un turno.", () -> esegui.accept(Azione.TORCIA));
        getChildren().addAll(fusibili, benda, batteria, torcia);
    }

    public void aggiorna(DatiVisualizzazione dati, Set<Azione> disponibili) {
        var zaino = dati.zaino();
        fusibili.setText("FUSIBILI     " + zaino.fusibili() + " / " + zaino.richiesti());
        benda.setText("[B]   Usa benda  × " + zaino.bende());
        batteria.setText("[R]   Usa batteria  × " + zaino.batterie());
        torcia.setText(dati.indicatori().accesa() ? "[T]   Spegni torcia" : "[T]   Accendi torcia");
        benda.setDisable(!disponibili.contains(Azione.USA_BENDA));
        batteria.setDisable(!disponibili.contains(Azione.USA_BATTERIA));
        torcia.setDisable(!disponibili.contains(Azione.TORCIA));
    }

    private void configura(Button pulsante, String descrizione, Runnable azione) {
        pulsante.setMaxWidth(Double.MAX_VALUE);
        pulsante.setTooltip(new Tooltip(descrizione));
        pulsante.setOnAction(evento -> azione.run());
    }
}
