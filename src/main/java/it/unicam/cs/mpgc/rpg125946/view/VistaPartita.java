package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione;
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
    private final Consumer<Azione> esegui;
    private Set<Azione> disponibili = Set.of();

    VistaPartita(Consumer<Azione> esegui, Runnable salva, Runnable menu) {
        super(14);
        this.esegui = Objects.requireNonNull(esegui);
        mappa = new DisegnatoreMappa(esegui);
        inventario = new VistaInventario(esegui);
        setPadding(new Insets(18, 24, 16, 24));
        setFocusTraversable(true);
        var istruzioni = new Label("Usa le frecce o WASD, oppure clicca su una casella vicina. "
                + "Muoviti verso un nemico per attaccarlo.");
        istruzioni.getStyleClass().add("secondario");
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
        mappa.aggiorna(dati.mappa());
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
        turno.getStyleClass().add("accento");
        Region spazio = new Region();
        HBox.setHgrow(spazio, Priority.ALWAYS);
        Button salvataggio = pulsante("Salva  [F5]", salva);
        salvataggio.getStyleClass().add("primario");
        var barra = new HBox(14, stanza, turno, spazio,
                pulsante("Attendi  [Spazio]", () -> esegui.accept(Azione.ATTENDI)),
                salvataggio, pulsante("Menu  [Esc]", menu));
        barra.setAlignment(Pos.CENTER_LEFT);
        return barra;
    }

    private Button pulsante(String testo, Runnable comando) {
        Button pulsante = new Button(testo);
        pulsante.setOnAction(evento -> comando.run());
        return pulsante;
    }

    private HBox areaDiGioco() {
        var pannelli = new VBox(14, statistiche, inventario);
        pannelli.setAlignment(Pos.CENTER);
        pannelli.setPrefWidth(250);
        pannelli.setMinWidth(USE_PREF_SIZE);
        HBox.setHgrow(mappa, Priority.ALWAYS);
        var area = new HBox(20, mappa, pannelli);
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
