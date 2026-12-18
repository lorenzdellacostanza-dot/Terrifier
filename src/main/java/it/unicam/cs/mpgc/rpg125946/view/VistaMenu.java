package it.unicam.cs.mpgc.rpg125946.view;

import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

public final class VistaMenu extends HBox {
    private final Label messaggio = new Label();

    public VistaMenu(Runnable nuova, Runnable carica, Runnable esci) {
        super(36);
        setAlignment(Pos.CENTER);
        Label settore = new Label("CENTRALE   /   SETTORE 03");
        settore.getStyleClass().add("accento");
        Label titolo = new Label("TERRIFIER");
        titolo.getStyleClass().add("titolo");
        Label obiettivo = new Label("La centrale è al buio. Trova un fusibile in ogni stanza e torna all’uscita a nord dell’atrio.");
        obiettivo.getStyleClass().add("introduzione");
        obiettivo.setWrapText(true);
        obiettivo.setMaxWidth(365);
        Button inizia = pulsante("Nuova partita", nuova);
        inizia.getStyleClass().add("primario");
        inizia.setDefaultButton(true);
        Button continua = pulsante("Carica partita", carica);
        Button chiudi = pulsante("Esci", esci);
        messaggio.setWrapText(true);
        messaggio.setMinHeight(46);
        messaggio.getStyleClass().add("accento");
        var comandi = new VBox(12, inizia, continua, chiudi);
        var colonna = new VBox(18, settore, titolo, obiettivo, comandi, messaggio);
        colonna.setPrefWidth(390);
        colonna.setMaxWidth(390);
        colonna.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(colonna, corridoio());
    }

    public void notifica(String testo) {
        messaggio.setText(testo);
    }

    private Button pulsante(String testo, Runnable azione) {
        Button pulsante = new Button(testo);
        pulsante.setPrefWidth(265);
        pulsante.getStyleClass().add("comando-menu");
        pulsante.setOnAction(evento -> azione.run());
        return pulsante;
    }

    private Canvas corridoio() {
        Canvas tela = new Canvas(390, 480);
        GraphicsContext g = tela.getGraphicsContext2D();
        g.setFill(new RadialGradient(0, 0, 195, 220, 275, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#c46431")), new Stop(0.46, Color.web("#48312a")),
                new Stop(1, Color.web("#101519"))));
        g.fillRect(0, 0, 390, 480);
        g.setStroke(Color.web("#0d1114"));
        g.setLineWidth(2);
        for (int x = -300; x < 760; x += 90) {
            g.strokeLine(195, 224, x, 480);
            g.strokeLine(195, 224, x, 0);
        }
        for (int d : new int[]{195, 154, 119, 90, 68}) {
            int alto = 224 - d;
            int basso = 224 + d;
            g.setStroke(Color.web("#141516"));
            g.setLineWidth(d / 10.0);
            g.strokeRect(195 - d, alto, 2 * d, 2 * d);
            g.setStroke(Color.web("#945332"));
            g.setLineWidth(2);
            g.strokeLine(195 - d + 6, alto, 195 - d + 6, basso);
            g.strokeLine(195 + d - 6, alto, 195 + d - 6, basso);
        }
        g.setFill(Color.web("#fbab50", 0.18));
        g.fillPolygon(new double[]{148, 242, 380, 10}, new double[]{290, 290, 480, 480}, 4);
        g.setFill(Color.web("#17191c"));
        g.fillRect(146, 174, 98, 116);
        g.setStroke(Color.web("#ffb75a"));
        g.strokeRect(146, 174, 98, 116);
        g.strokeLine(195, 175, 195, 290);
        g.setFill(Color.web("#ffcf77"));
        g.fillRect(171, 159, 48, 5);
        g.fillRect(144, 289, 102, 4);
        for (int x = 181; x <= 205; x += 12) {
            g.fillRect(x, 226, 5, 10);
        }
        g.setStroke(Color.web("#090d10"));
        g.setLineWidth(5);
        g.beginPath();
        g.moveTo(40, 0);
        g.bezierCurveTo(58, 143, 240, 56, 345, 122);
        g.moveTo(85, 0);
        g.bezierCurveTo(98, 103, 172, 143, 304, 50);
        g.stroke();
        return tela;
    }
}
