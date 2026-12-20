package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class VistaGiocoJavaFX implements VistaGioco {
    private final Stage finestra;
    private final Scene scena = new Scene(new StackPane(), 1024, 680);
    private VistaMenu menu;
    private VistaPartita partita;
    private Runnable nuovaPartita;
    private Runnable tornaAlMenu;

    public VistaGiocoJavaFX(Stage finestra) {
        this.finestra = Objects.requireNonNull(finestra);
        var stile = Objects.requireNonNull(getClass().getResource("/terrifier.css"), "Stile di gioco mancante");
        scena.getStylesheets().add(stile.toExternalForm());
        finestra.setTitle("Terrifier");
        finestra.getIcons().add(Atlante.GIOCATORE);
        finestra.setMinWidth(900);
        finestra.setMinHeight(640);
        finestra.setScene(scena);
    }

    public void configuraMenu(Runnable nuovaPartita, Runnable caricaPartita) {
        this.nuovaPartita = Objects.requireNonNull(nuovaPartita);
        menu = new VistaMenu(nuovaPartita, Objects.requireNonNull(caricaPartita), finestra::close);
    }

    public void configuraPartita(Consumer<Azione> esegui, Runnable salva, Runnable tornaAlMenu,
                                 BooleanSupplier modificheNonSalvate) {
        this.tornaAlMenu = Objects.requireNonNull(tornaAlMenu);
        Objects.requireNonNull(salva);
        Objects.requireNonNull(modificheNonSalvate);
        partita = new VistaPartita(esegui, salva, () -> {
            if (consentiUscita(modificheNonSalvate, salva)) {
                tornaAlMenu.run();
            }
        });
        finestra.setOnCloseRequest(evento -> {
            if (!consentiUscita(modificheNonSalvate, salva)) {
                evento.consume();
            }
        });
    }

    @Override
    public void mostraMenu() {
        menu.notifica("");
        scena.setRoot(menu);
    }

    @Override
    public void mostraPartita(DatiVisualizzazione dati, Set<Azione> azioniInventario) {
        partita.aggiorna(dati, azioniInventario);
        if (scena.getRoot() != partita) {
            scena.setRoot(partita);
            partita.requestFocus();
        }
    }

    @Override
    public void mostraFinePartita(DatiVisualizzazione dati) {
        scena.setRoot(new VistaFinePartita(dati, nuovaPartita, tornaAlMenu));
    }

    @Override
    public void notifica(String messaggio) {
        if (scena.getRoot() == menu) {
            menu.notifica(messaggio);
        } else if (scena.getRoot() == partita) {
            partita.notifica(messaggio);
        }
    }

    private boolean consentiUscita(BooleanSupplier modificheNonSalvate, Runnable salva) {
        if (!modificheNonSalvate.getAsBoolean()) {
            return true;
        }
        var conferma = new ButtonType("Salva", ButtonData.YES);
        var scarta = new ButtonType("Esci senza salvare", ButtonData.OTHER);
        var annulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
        var dialogo = new Alert(Alert.AlertType.CONFIRMATION,
                "Salvando sostituirai la partita precedente.", conferma, scarta, annulla);
        dialogo.initOwner(finestra);
        dialogo.setTitle("Terrifier");
        dialogo.setHeaderText("Vuoi salvare i progressi prima di uscire?");
        dialogo.setGraphic(Atlante.icona(Atlante.TORCIA, 48));
        var pannello = dialogo.getDialogPane();
        pannello.getStylesheets().addAll(scena.getStylesheets());
        pannello.lookupButton(conferma).getStyleClass().add("primario");
        var scelta = dialogo.showAndWait().orElse(annulla);
        if (scelta == conferma) {
            salva.run();
            return !modificheNonSalvate.getAsBoolean();
        }
        return scelta == scarta;
    }
}
