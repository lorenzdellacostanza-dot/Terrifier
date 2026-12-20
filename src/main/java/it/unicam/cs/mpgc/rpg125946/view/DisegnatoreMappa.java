package it.unicam.cs.mpgc.rpg125946.view;

import it.unicam.cs.mpgc.rpg125946.model.game.Azione;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione.Avversario;
import it.unicam.cs.mpgc.rpg125946.model.game.DatiVisualizzazione.Mappa;
import it.unicam.cs.mpgc.rpg125946.model.items.TipoOggetto;
import it.unicam.cs.mpgc.rpg125946.model.map.Casella;
import it.unicam.cs.mpgc.rpg125946.model.map.Posizione;
import it.unicam.cs.mpgc.rpg125946.model.map.TipoCasella;
import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.function.Consumer;

public final class DisegnatoreMappa extends Region {
    private static final int BASE = 64;
    private static final Color BUIO = Color.web("#030b12", 0.63);
    private static final Color ORO = Color.web("#ffc451");
    private static final Color VERDE = Color.web("#80ffcf");
    private static final Color ROSSO = Color.web("#ff5648");
    private static final Color PASSO = Color.web("#ead9b4", 0.68);
    private static final Color INCHIOSTRO = Color.web("#060c10", 0.9);
    private static final Font SCRITTA = Font.font("Consolas", FontWeight.BOLD, 18);

    private final Canvas tela = new Canvas();
    private final GraphicsContext g = tela.getGraphicsContext2D();
    private final Tooltip descrizione = new Tooltip();
    private final Rectangle selezione = new Rectangle();
    private Mappa mappa;
    private boolean torciaAccesa;
    private double lato;

    public DisegnatoreMappa(Consumer<Azione> esegui) {
        setMinSize(260, 180);
        setPrefSize(676, 468);
        selezione.setManaged(false);
        selezione.setMouseTransparent(true);
        selezione.setFill(Color.web("#fff5d0", 0.12));
        selezione.setStrokeWidth(2);
        selezione.setVisible(false);
        getChildren().addAll(tela, selezione);
        descrizione.setShowDelay(Duration.millis(250));
        Tooltip.install(tela, descrizione);
        tela.setOnMouseMoved(evento -> evidenzia(cella(evento.getX(), evento.getY())));
        tela.setOnMouseExited(evento -> selezione.setVisible(false));
        tela.setOnMouseClicked(evento -> {
            if (evento.getButton() == MouseButton.PRIMARY) {
                muovi(cella(evento.getX(), evento.getY()), esegui);
            }
        });
    }

    public void aggiorna(Mappa mappa) {
        aggiorna(mappa, true);
    }

    public void aggiorna(Mappa mappa, boolean torciaAccesa) {
        this.mappa = mappa;
        this.torciaAccesa = torciaAccesa;
        descrizione.hide();
        selezione.setVisible(false);
        tela.setCursor(Cursor.DEFAULT);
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
        tela.relocate(Math.round((getWidth() - tela.getWidth()) / 2),
                Math.round((getHeight() - tela.getHeight()) / 2));
        selezione.setVisible(false);
        g.setTransform(lato / BASE, 0, 0, lato / BASE, 0, 0);
        g.setFont(SCRITTA);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        mappa.griglia().forEach(this::disegnaCasella);
        mappa.griglia().forEach(this::luciAmbiente);
        if (torciaAccesa) {
            illumina(mappa.giocatore(), ORO, 3.2, 0.30);
        }
        mappa.oggetti().forEach(this::oggetto);
        mappa.nemici().forEach(this::nemico);
        giocatore(mappa.giocatore());
    }

    private Posizione cella(double x, double y) {
        return new Posizione((int) (x / lato), (int) (y / lato));
    }

    private void muovi(Posizione destinazione, Consumer<Azione> esegui) {
        for (Azione azione : Azione.values()) {
            if (azione.direzione().map(mappa.giocatore()::sposta).filter(destinazione::equals).isPresent()) {
                esegui.accept(azione);
                return;
            }
        }
    }

    private void evidenzia(Posizione p) {
        descrizione.setText(descrivi(p));
        boolean vicina = mappa.giocatore().adiacenteA(p)
                && mappa.griglia().getOrDefault(p, Casella.MURO).tipo().percorribile();
        tela.setCursor(vicina ? Cursor.HAND : Cursor.DEFAULT);
        selezione.setVisible(vicina);
        if (vicina) {
            selezione.setStroke(mappa.nemici().containsKey(p) ? ROSSO : ORO);
            selezione.setWidth(lato - 2);
            selezione.setHeight(lato - 2);
            selezione.setX(tela.getLayoutX() + p.x() * lato + 1);
            selezione.setY(tela.getLayoutY() + p.y() * lato + 1);
        }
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
        int x = p.x() * BASE;
        int y = p.y() * BASE;
        Image tessera = Scenografia.tessera(mappa, p, casella);
        g.drawImage(tessera, x, y, BASE, BASE);
        if (casella.tipo() == TipoCasella.PORTA) {
            porta(x, y, p.x() == 0 ? -1 : 1);
        } else if (casella.tipo() == TipoCasella.USCITA) {
            g.setFill(INCHIOSTRO);
            g.fillRect(x + 9, y + 23, 46, 22);
            g.setFill(VERDE);
            g.fillText("EXIT", x + 32, y + 34);
        } else if (!mappa.visibili().contains(p) && tessera != Atlante.ALLARME && tessera != Atlante.NEON) {
            g.setFill(BUIO);
            g.fillRect(x, y, BASE, BASE);
        } else if (casella.tipo() == TipoCasella.PAVIMENTO && mappa.giocatore().adiacenteA(p)) {
            g.setFill(PASSO);
            g.fillOval(x + 29, y + 29, 6, 6);
        }
    }

    private void luciAmbiente(Posizione p, Casella casella) {
        Image tessera = Scenografia.tessera(mappa, p, casella);
        if (tessera == Atlante.ALLARME) {
            illumina(p, ROSSO, 1.8, 0.40);
        } else if (tessera == Atlante.NEON || tessera == Atlante.USCITA) {
            illumina(p, VERDE, 1.6, 0.28);
        } else if (tessera == Atlante.PORTA) {
            illumina(p, ORO, 1.6, 0.24);
        }
    }

    private void porta(int x, int y, int verso) {
        g.setStroke(ORO);
        g.setLineWidth(4);
        g.strokeLine(x + 19, y + 34, x + 45, y + 34);
        g.strokeLine(x + 32, y + 23, x + 32 + 12 * verso, y + 34);
        g.strokeLine(x + 32, y + 45, x + 32 + 12 * verso, y + 34);
    }

    private void illumina(Posizione p, Color luce, double raggio, double intensita) {
        double x = (p.x() + 0.5) * BASE;
        double y = (p.y() + 0.5) * BASE;
        double r = raggio * BASE;
        g.setFill(new RadialGradient(0, 0, x, y, r, false, CycleMethod.NO_CYCLE,
                new Stop(0, luce.deriveColor(0, 1, 1, intensita)),
                new Stop(1, luce.deriveColor(0, 1, 1, 0))));
        g.fillRect(x - r, y - r, 2 * r, 2 * r);
    }

    private void giocatore(Posizione p) {
        int x = p.x() * BASE;
        int y = p.y() * BASE;
        g.setStroke(ORO);
        g.setLineWidth(2);
        g.strokeRoundRect(x + 1, y + 1, BASE - 2, BASE - 2, 9, 9);
        g.drawImage(Atlante.GIOCATORE, x, y, BASE, BASE);
    }

    private void nemico(Posizione p, Avversario nemico) {
        int x = p.x() * BASE;
        int y = p.y() * BASE;
        illumina(p, ROSSO, 0.85, 0.60);
        g.drawImage(Atlante.nemico(nemico.tipo()), x + 3, y, 58, 58);
        g.setFill(INCHIOSTRO);
        g.fillRect(x + 7, y + 56, 50, 8);
        g.setFill(ROSSO);
        g.fillRect(x + 9, y + 58, 46.0 * nemico.salute() / nemico.tipo().salute(), 4);
    }

    private void oggetto(Posizione p, TipoOggetto tipo) {
        if (mappa.nemici().containsKey(p)) {
            return;
        }
        illumina(p, tipo == TipoOggetto.FUSIBILE ? ORO : VERDE, 0.68, 0.55);
        g.drawImage(Atlante.oggetto(tipo), p.x() * BASE + 6, p.y() * BASE + 6, 52, 52);
    }
}
