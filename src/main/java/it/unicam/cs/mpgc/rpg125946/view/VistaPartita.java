package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;
import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

final class VistaPartita extends VBox {
    private final Label stanza = new Label();
    private final Label turno = new Label();
    private final Label eventi = new Label();
    private final VistaStatistiche statistiche = new VistaStatistiche();
    private final VistaInventario inventario;
    private final DisegnatoreMappa mappa;
    private final DoubleProperty proporzioneMappa = new SimpleDoubleProperty();
    private final Consumer<Azione> esegui;
    private Set<Azione> disponibili = Set.of();

    VistaPartita(Consumer<Azione> esegui, Runnable salva, Runnable menu) {
        super(11);
        this.esegui = Objects.requireNonNull(esegui);
        mappa = new DisegnatoreMappa(esegui);
        inventario = new VistaInventario(esegui);
        getStyleClass().add("gioco");
        setPadding(new Insets(16, 24, 12, 24));
        setFocusTraversable(true);
        var istruzioni = new Label("Usa le frecce, WASD o un clic per muoverti. "
                + "Per attaccare, muoviti verso un nemico adiacente.");
        istruzioni.getStyleClass().add("secondario");
        eventi.setGraphic(simbolo("fulmine"));
        eventi.getStyleClass().add("eventi");
        eventi.setMaxWidth(Double.MAX_VALUE);
        eventi.setMinHeight(54);
        eventi.setWrapText(true);
        getChildren().addAll(intestazione(salva, menu), areaDiGioco(), eventi, istruzioni);
        addEventFilter(KeyEvent.KEY_PRESSED, evento -> gestisciTasto(evento, salva, menu));
    }

    void aggiorna(DatiVisualizzazione dati, Set<Azione> azioniInventario) {
        disponibili = Set.copyOf(azioniInventario);
        stanza.setText(dati.mappa().stanza());
        turno.setText("TURNO  " + dati.turno());
        proporzioneMappa.set((double) dati.mappa().larghezza() / dati.mappa().altezza());
        mappa.aggiorna(dati.mappa(), dati.indicatori().accesa());
        statistiche.aggiorna(dati.indicatori());
        inventario.aggiorna(dati, disponibili);
        notifica(dati.eventi().isEmpty() ? obiettivo(dati.zaino()) : String.join("   ", dati.eventi()));
    }

    void notifica(String messaggio) {
        eventi.setText(messaggio);
    }

    private String obiettivo(DatiVisualizzazione.Zaino zaino) {
        return zaino.fusibili() >= zaino.richiesti()
                ? "Hai tutti i fusibili. Raggiungi l’uscita a nord dell’atrio."
                : "Cerca un fusibile in ogni stanza per riattivare l’uscita dell’atrio.";
    }

    private HBox intestazione(Runnable salva, Runnable menu) {
        stanza.getStyleClass().add("marchio");
        stanza.setGraphic(simbolo("settore-stanza"));
        stanza.setGraphicTextGap(10);
        turno.getStyleClass().add("accento");
        Region spazio = new Region();
        HBox.setHgrow(spazio, Priority.ALWAYS);
        Button salvataggio = pulsante("Salva  [F5]", "salva", salva);
        salvataggio.getStyleClass().add("primario");
        var barra = new HBox(14, stanza, turno, spazio,
                pulsante("Attendi  [Spazio]", "attendi", () -> esegui.accept(Azione.ATTENDI)),
                salvataggio, pulsante("Menu  [Esc]", "menu", menu));
        barra.setAlignment(Pos.CENTER_LEFT);
        return barra;
    }

    private Region simbolo(String nome) {
        var icona = new Region();
        icona.getStyleClass().addAll("simbolo", nome);
        return icona;
    }

    private Button pulsante(String testo, String icona, Runnable comando) {
        Button pulsante = new Button(testo, simbolo(icona));
        pulsante.setGraphicTextGap(9);
        pulsante.setOnAction(evento -> comando.run());
        return pulsante;
    }

    private HBox areaDiGioco() {
        var pannelli = new VBox(12, statistiche, inventario);
        pannelli.setAlignment(Pos.CENTER);
        pannelli.prefWidthProperty().bind(Bindings.max(250, Bindings.min(300, widthProperty().multiply(0.25))));
        pannelli.setMinWidth(USE_PREF_SIZE);
        pannelli.setMaxWidth(USE_PREF_SIZE);
        HBox.setHgrow(mappa, Priority.ALWAYS);
        var area = new HBox(20, mappa, pannelli);
        mappa.maxWidthProperty().bind(area.heightProperty().multiply(proporzioneMappa));
        area.setAlignment(Pos.CENTER);
        VBox.setVgrow(area, Priority.ALWAYS);
        return area;
    }

    private void gestisciTasto(KeyEvent evento, Runnable salva, Runnable menu) {
        if (evento.isAltDown() || evento.isControlDown() || evento.isMetaDown()) {
            return;
        }
        switch (evento.getCode()) {
            case UP, W -> esegui.accept(Azione.NORD);
            case RIGHT, D -> esegui.accept(Azione.EST);
            case DOWN, S -> esegui.accept(Azione.SUD);
            case LEFT, A -> esegui.accept(Azione.OVEST);
            case SPACE -> esegui.accept(Azione.ATTENDI);
            case B -> usaSeDisponibile(Azione.USA_BENDA);
            case R -> usaSeDisponibile(Azione.USA_BATTERIA);
            case T -> usaSeDisponibile(Azione.TORCIA);
            case F5 -> salva.run();
            case ESCAPE -> menu.run();
            default -> { return; }
        }
        evento.consume();
    }

    private void usaSeDisponibile(Azione azione) {
        if (disponibili.contains(azione)) {
            esegui.accept(azione);
        }
    }
}
