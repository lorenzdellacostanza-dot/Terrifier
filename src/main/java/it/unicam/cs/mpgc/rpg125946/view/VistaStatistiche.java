package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione.Indicatori;
import it.unicam.cs.mpgc.rpg125946.model.items.Torcia;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class VistaStatistiche extends VBox {
    private final Label salute = new Label();
    private final ProgressBar vita = barra("vita");
    private final Label torcia = new Label();
    private final Label carica = new Label();
    private final ProgressBar energia = barra("energia");
    private final Label livello = new Label();
    private final Label abilita = new Label();
    private final Label progresso = new Label();

    public VistaStatistiche() {
        super(6);
        getStyleClass().add("pannello");
        abilita.getStyleClass().add("attributi");
        progresso.getStyleClass().add("secondario");
        getChildren().addAll(profilo(), indicatore(new Label("Salute"), salute), vita,
                indicatore(torcia, carica), energia, abilita, progresso);
    }

    public void aggiorna(Indicatori stato) {
        salute.setText(stato.salute() + " / " + stato.massima());
        vita.setProgress((double) stato.salute() / stato.massima());
        torcia.setText(stato.accesa() ? "Torcia accesa" : "Torcia spenta");
        carica.setText(stato.carica() + " / " + Torcia.CAPACITA);
        energia.setProgress((double) stato.carica() / Torcia.CAPACITA);
        livello.setText("LIV. " + stato.livello() + "   /   " + stato.esperienza() + " PE");
        abilita.setText("Attacco  " + stato.statistiche().attacco() + "      Difesa  " + stato.statistiche().difesa());
        progresso.setText(stato.alProssimoLivello() + " PE al livello successivo");
    }

    private HBox profilo() {
        var ritratto = Atlante.icona(Atlante.GIOCATORE, 46);
        ritratto.setViewport(new Rectangle2D(24, 0, 80, 80));
        var nome = new Label("Sopravvissuto");
        nome.getStyleClass().add("nome-giocatore");
        livello.getStyleClass().add("accento");
        var profilo = new HBox(10, ritratto, new VBox(3, nome, livello));
        profilo.setAlignment(Pos.CENTER_LEFT);
        profilo.getStyleClass().add("profilo");
        return profilo;
    }

    private HBox indicatore(Label nome, Label valore) {
        nome.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nome, Priority.ALWAYS);
        valore.getStyleClass().add("monospazio");
        var riga = new HBox(nome, valore);
        riga.setAlignment(Pos.CENTER_LEFT);
        return riga;
    }

    private static ProgressBar barra(String stile) {
        var barra = new ProgressBar();
        barra.getStyleClass().add(stile);
        barra.setMaxWidth(Double.MAX_VALUE);
        return barra;
    }
}
