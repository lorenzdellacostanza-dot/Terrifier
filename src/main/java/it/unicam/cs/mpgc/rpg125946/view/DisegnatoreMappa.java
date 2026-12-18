package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione.Avversario;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione.Mappa;
import it.unicam.cs.mpgc.rpg125946.model.items.TipoOggetto;
import it.unicam.cs.mpgc.rpg125946.model.map.Casella;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.function.Consumer;

public final class DisegnatoreMappa extends Region {
    private static final double BASE = 48;
    private static final Color LUCE = Color.web("#303f43");
    private static final Color BUIO = Color.web("#192226");
    private static final Color ORO = Color.web("#ffd177");
    private static final Color VERDE = Color.web("#75e7ce");
    private static final Color ROSSO = Color.web("#ff8277");
    private static final Color INCHIOSTRO = Color.web("#0d151a");
    private static final Font SIMBOLO = Font.font("Monospaced", FontWeight.BOLD, 18);

    private final Canvas tela = new Canvas();
    private final GraphicsContext g = tela.getGraphicsContext2D();
    private final Tooltip descrizione = new Tooltip();
    private Mappa mappa;
    private double lato;

    public DisegnatoreMappa(Consumer<Azione> esegui) {
        setMinSize(260, 180);
        setPrefSize(676, 468);
        getChildren().add(tela);
        Tooltip.install(tela, descrizione);
        tela.setOnMouseMoved(evento -> descrizione.setText(descrivi(cella(evento.getX(), evento.getY()))));
        tela.setOnMouseClicked(evento -> {
            Posizione clic = cella(evento.getX(), evento.getY());
            for (Azione azione : Azione.values()) {
                if (azione.direzione().map(mappa.giocatore()::sposta).filter(clic::equals).isPresent()) {
                    esegui.accept(azione);
                    return;
                }
            }
        });
    }

    public void aggiorna(Mappa mappa) {
        this.mappa = mappa;
        descrizione.hide();
        requestLayout();
    }

    @Override
    protected void layoutChildren() {
        if (mappa == null) {
            return;
        }
        lato = Math.floor(Math.min(getWidth() / mappa.larghezza(), getHeight() / mappa.altezza()));
        tela.setWidth(lato * mappa.larghezza());
        tela.setHeight(lato * mappa.altezza());
        tela.relocate((getWidth() - tela.getWidth()) / 2, (getHeight() - tela.getHeight()) / 2);
        g.setFill(INCHIOSTRO);
        g.fillRect(0, 0, tela.getWidth(), tela.getHeight());
        g.setFont(SIMBOLO);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        mappa.griglia().forEach(this::disegnaCasella);
    }

    private Posizione cella(double x, double y) {
        return new Posizione((int) (x / lato), (int) (y / lato));
    }

    private String descrivi(Posizione p) {
        if (p.equals(mappa.giocatore())) {
            return "La tua posizione";
        }
        if (mappa.nemici().containsKey(p)) {
            var nemico = mappa.nemici().get(p);
            return nemico.tipo().nome() + "   " + nemico.salute() + " PS";
        }
        if (mappa.oggetti().containsKey(p)) {
            return mappa.oggetti().get(p).crea().nome();
        }
        Casella cella = mappa.griglia().getOrDefault(p, Casella.MURO);
        return switch (cella.tipo()) {
            case MURO -> "Muro";
            case PORTA -> "Verso " + cella.porta().orElseThrow().destinazione();
            case USCITA -> "Uscita di emergenza";
            case PAVIMENTO -> mappa.visibili().contains(p) ? "Pavimento" : "Fuori dal campo visivo";
        };
    }

    private void disegnaCasella(Posizione p, Casella casella) {
        g.save();
        g.translate(p.x() * lato, p.y() * lato);
        g.scale(lato / BASE, lato / BASE);
        boolean visibile = mappa.visibili().contains(p);
        g.setFill(visibile ? LUCE : BUIO);
        g.fillRect(1, 1, 46, 46);
        switch (casella.tipo()) {
            case MURO -> muro(visibile);
            case PORTA -> porta(p.x() == 0 ? -1 : 1);
            case USCITA -> uscita();
            case PAVIMENTO -> {
                if (mappa.giocatore().adiacenteA(p)) {
                    g.setFill(Color.web("#82a4a4"));
                    g.fillOval(22, 22, 4, 4);
                }
            }
        }
        if (p.equals(mappa.giocatore())) {
            giocatore();
        } else if (mappa.nemici().containsKey(p)) {
            nemico(mappa.nemici().get(p));
        } else if (mappa.oggetti().containsKey(p)) {
            oggetto(mappa.oggetti().get(p));
        }
        g.restore();
    }

    private void muro(boolean visibile) {
        g.setFill(visibile ? Color.web("#63757a") : Color.web("#35454b"));
        g.fillRect(1, 1, 46, 38);
        g.setFill(visibile ? Color.web("#7a898c") : Color.web("#46565b"));
        g.fillRect(1, 1, 46, 3);
        g.setFill(Color.web("#182126"));
        g.fillRect(1, 39, 46, 8);
    }

    private void porta(int verso) {
        g.setFill(ORO);
        g.fillRoundRect(4, 4, 40, 40, 4, 4);
        g.setStroke(INCHIOSTRO);
        g.setLineWidth(4);
        g.strokeLine(12, 24, 36, 24);
        g.strokeLine(24, 14, 24 + verso * 12, 24);
        g.strokeLine(24, 34, 24 + verso * 12, 24);
    }

    private void uscita() {
        g.setFill(VERDE);
        g.fillRoundRect(3, 3, 42, 42, 4, 4);
        g.setFill(INCHIOSTRO);
        g.fillText("EXIT", 24, 25, 38);
    }

    private void giocatore() {
        g.setFill(INCHIOSTRO);
        g.fillOval(4, 4, 40, 40);
        g.setStroke(VERDE);
        g.setLineWidth(2);
        g.strokeOval(5, 5, 38, 38);
        g.setFill(VERDE);
        g.fillOval(18, 12, 12, 12);
        g.fillRoundRect(13, 26, 22, 10, 9, 9);
    }

    private void nemico(Avversario nemico) {
        g.setFill(ROSSO);
        g.fillPolygon(new double[]{24, 43, 24, 5}, new double[]{2, 20, 38, 20}, 4);
        String codice = switch (nemico.tipo()) {
            case GUARDIA -> "G";
            case RONDA -> "R";
            case CACCIATORE -> "C";
        };
        g.setFill(INCHIOSTRO);
        g.fillText(codice, 24, 20);
        g.fillRect(8, 41, 32, 3);
        g.setFill(ROSSO);
        g.fillRect(8, 41, 32.0 * nemico.salute() / nemico.tipo().salute(), 3);
    }

    private void oggetto(TipoOggetto tipo) {
        switch (tipo) {
            case FUSIBILE -> {
                g.setFill(ORO);
                g.fillRect(18, 10, 12, 28);
                g.fillRect(15, 8, 18, 6);
                g.fillRect(15, 34, 18, 6);
                g.setFill(INCHIOSTRO);
                g.fillRect(22, 16, 4, 16);
            }
            case BENDA -> {
                g.setFill(Color.WHITE);
                g.fillRoundRect(10, 13, 28, 22, 5, 5);
                g.setFill(Color.web("#237b72"));
                g.fillRect(21, 16, 6, 16);
                g.fillRect(16, 21, 16, 6);
            }
            case BATTERIA -> {
                g.setFill(VERDE);
                g.fillRect(9, 16, 28, 16);
                g.fillRect(37, 20, 4, 8);
                g.setFill(INCHIOSTRO);
                g.fillRect(12, 19, 22, 10);
                g.setFill(VERDE);
                g.fillRect(14, 21, 11, 6);
            }
        }
    }
}
