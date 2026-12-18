package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione.Indicatori;
import it.unicam.cs.mpgc.rpg125946.model.items.Torcia;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;

public final class VistaStatistiche extends VBox {
    private final Label salute = new Label();
    private final ProgressBar vita = new ProgressBar();
    private final Label torcia = new Label();
    private final ProgressBar energia = new ProgressBar();
    private final Label livello = new Label();
    private final Label abilita = new Label();

    public VistaStatistiche() {
        super(9);
        getStyleClass().add("pannello");
        vita.getStyleClass().add("vita");
        energia.getStyleClass().add("energia");
        vita.setMaxWidth(Double.MAX_VALUE);
        energia.setMaxWidth(Double.MAX_VALUE);
        livello.getStyleClass().add("monospazio");
        abilita.getStyleClass().add("secondario");
        getChildren().addAll(salute, vita, torcia, energia, livello, abilita);
    }

    public void aggiorna(Indicatori stato) {
        salute.setText("Salute     " + stato.salute() + " / " + stato.massima());
        vita.setProgress((double) stato.salute() / stato.massima());
        String luce = stato.accesa() ? "accesa" : "spenta";
        torcia.setText("Torcia " + luce + "     " + stato.carica() + " / " + Torcia.CAPACITA);
        energia.setProgress((double) stato.carica() / Torcia.CAPACITA);
        livello.setText("LIV. " + stato.livello() + "    " + stato.esperienza() + " PE");
        abilita.setText("Attacco " + stato.statistiche().attacco() + "    Difesa " + stato.statistiche().difesa()
                + "\n" + stato.alProssimoLivello() + " PE al livello successivo");
    }
}
