package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;
import it.unicam.cs.mpgc.rpg125946.model.game.StatoPartita;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public final class VistaFinePartita extends VBox {
    public VistaFinePartita(DatiVisualizzazione dati, Runnable nuova, Runnable menu) {
        super(20);
        setAlignment(Pos.CENTER);
        boolean vittoria = dati.stato() == StatoPartita.VITTORIA;
        Label titolo = new Label(vittoria ? "Sei fuori." : "Buio totale.");
        titolo.getStyleClass().add("titolo");
        Label esito = new Label(vittoria ? "USCITA RIATTIVATA" : "SEGNALE PERSO");
        esito.getStyleClass().add(vittoria ? "accento" : "pericolo");
        Label riepilogo = new Label("Turni  " + dati.turno() + "     Fusibili  " + dati.zaino().fusibili()
                + " / " + dati.zaino().richiesti() + "     Esperienza  " + dati.indicatori().esperienza());
        riepilogo.getStyleClass().add("monospazio");
        Button riprova = new Button("Nuova partita");
        riprova.getStyleClass().add("primario");
        riprova.setOnAction(evento -> nuova.run());
        riprova.setDefaultButton(true);
        Button indietro = new Button("Torna al menu");
        indietro.setOnAction(evento -> menu.run());
        getChildren().addAll(esito, titolo, riepilogo, riprova, indietro);
    }
}
