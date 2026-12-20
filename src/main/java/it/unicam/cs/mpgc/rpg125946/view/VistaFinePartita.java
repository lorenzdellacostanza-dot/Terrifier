package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;
import it.unicam.cs.mpgc.rpg125946.model.game.StatoPartita;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class VistaFinePartita extends SchermataIllustrata {
    public VistaFinePartita(DatiVisualizzazione dati, Runnable nuova, Runnable menu) {
        super(dati.stato() == StatoPartita.VITTORIA ? "uscita" : "buio");
        boolean vittoria = dati.stato() == StatoPartita.VITTORIA;
        var esito = new Label(vittoria ? "USCITA RIATTIVATA" : "SEGNALE PERSO");
        esito.getStyleClass().addAll("settore", vittoria ? "vittoria" : "sconfitta");
        var titolo = new Label(vittoria ? "Sei fuori." : "Buio totale.");
        titolo.getStyleClass().add("titolo");

        var zaino = dati.zaino();
        var riepilogo = new HBox(32, risultato("TURNI", Integer.toString(dati.turno())),
                risultato("FUSIBILI", zaino.fusibili() + " / " + zaino.richiesti()),
                risultato("ESPERIENZA", Integer.toString(dati.indicatori().esperienza())));
        riepilogo.getStyleClass().add("riepilogo");
        VBox.setMargin(riepilogo, new Insets(0, 0, 18, 0));

        var riprova = pulsante("Nuova partita", "avvia", nuova);
        riprova.getStyleClass().add("primario");
        riprova.setDefaultButton(true);
        var indietro = pulsante("Torna al menu", "indietro", menu);
        colonna.getChildren().addAll(esito, titolo, riepilogo, new VBox(10, riprova, indietro));
    }

    private VBox risultato(String nome, String valore) {
        var etichetta = new Label(nome);
        etichetta.getStyleClass().add("didascalia");
        var numero = new Label(valore);
        numero.getStyleClass().add("marchio");
        return new VBox(4, etichetta, numero);
    }
}
