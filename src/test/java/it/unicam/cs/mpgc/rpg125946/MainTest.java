package it.unicam.cs.mpgc.rpg125946;

import it.unicam.cs.mpgc.rpg125946.persistence.ArchivioSalvataggiSQLite;
import it.unicam.cs.mpgc.rpg125946.persistence.database.GestoreDatabase;
import it.unicam.cs.mpgc.rpg125946.view.VistaFinePartita;
import it.unicam.cs.mpgc.rpg125946.view.VistaMenu;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.PickResult;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.junit.jupiter.api.io.TempDir;

import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static javafx.scene.input.KeyCode.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIf("graficaDisponibile")
class MainTest {
    @TempDir
    Path cartella;
    private Scene scena;

    static boolean graficaDisponibile() {
        return !GraphicsEnvironment.isHeadless();
    }

    @BeforeAll
    static void avviaJavaFX() {
        Platform.startup(() -> Platform.setImplicitExit(false));
    }

    @AfterAll
    static void chiudiJavaFX() {
        Platform.exit();
    }

    @Test
    void ilMenuCaricaFondaleETitoloDalleRisorse() throws Exception {
        nellaFinestra(() -> {
            var menu = assertInstanceOf(VistaMenu.class, scena.getRoot());
            menu.applyCss();
            var fondale = menu.getBackground().getImages().getFirst().getImage();
            assertFalse(fondale.isError());
            var titolo = assertInstanceOf(ImageView.class, menu.lookup("ImageView"));
            assertFalse(titolo.getImage().isError());
            assertEquals("Terrifier", titolo.getAccessibleText());
        });
    }

    @Test
    void ilClicSegueLeCaselleDopoIlRidimensionamento() throws Exception {
        nellaFinestra(() -> {
            pulsante("Nuova partita").fire();
            var tela = assertInstanceOf(Canvas.class, scena.lookup("Canvas"));
            ridimensiona(880, 596);
            double larghezza = tela.getWidth();
            clicSuCasella(tela, 6, 5);
            verificaTesto("TURNO 1");
            ridimensiona(1320, 840);
            assertTrue(tela.getWidth() > larghezza);
            clicSuCasella(tela, 6, 4);
            clicSuCasella(tela, 6, 3);
            verificaTesto("FUSIBILI 1 / 3");
        });
    }

    @Test
    void senzaSalvataggioIlMenuRestaUtilizzabile() throws Exception {
        nellaFinestra(() -> {
            pulsante("Carica partita").fire();
            assertInstanceOf(VistaMenu.class, scena.getRoot());
            verificaTesto("Nessuna partita salvata.");
            pulsante("Nuova partita").fire();
            verificaTesto("TURNO 0");
            premi(ESCAPE);
            assertInstanceOf(VistaMenu.class, scena.getRoot());
        });
    }

    @Test
    void riapreLaPartitaSalvataInUnaNuovaFinestra() throws Exception {
        nellaFinestra(() -> {
            pulsante("Nuova partita").fire();
            premi(W, UP, W, T, F5);
            verificaTesto("Partita salvata al turno 3.");
            premi(ESCAPE);
            assertInstanceOf(VistaMenu.class, scena.getRoot());
        });
        nellaFinestra(() -> {
            pulsante("Carica partita").fire();
            verificaTesto("TURNO 3");
            verificaTesto("FUSIBILI 1 / 3");
            assertFalse(pulsante("Accendi torcia").isDisabled());
        });
    }

    @Test
    void tastiEPulsantiRispettanoLaDisponibilitaDegliOggetti() throws Exception {
        nellaFinestra(() -> {
            pulsante("Nuova partita").fire();
            var benda = pulsante("Usa benda");
            assertTrue(benda.isDisabled());
            var eventi = (Label) scena.lookup(".eventi");
            String obiettivo = eventi.getText();
            premi(B, R);
            assertEquals(obiettivo, eventi.getText());
            verificaTesto("TURNO 0");
            premi(UP, UP, UP);
            assertFalse(benda.isDisabled());
            premi(B);
            assertTrue(benda.isDisabled());
            verificaTesto("TURNO 4");
            pulsante("Attendi").fire();
            verificaTesto("TURNO 5");
        });
    }

    @Test
    void laBatteriaRaccoltaSiPuoUsareUnaVoltaSola() throws Exception {
        nellaFinestra(() -> {
            pulsante("Nuova partita").fire();
            var batteria = pulsante("Usa batteria");
            assertTrue(batteria.isDisabled());
            premi(W, W, D, D, D, D, W, W);
            assertFalse(batteria.isDisabled());
            premi(R, R);
            assertTrue(batteria.isDisabled());
            verificaTesto("TURNO 9");
            verificaTesto("Torcia ricaricata.");
        });
    }

    @Test
    void dallaSconfittaSiPuoRicominciare() throws Exception {
        nellaFinestra(() -> {
            pulsante("Nuova partita").fire();
            premi(W, W, W);
            for (int i = 0; i < 15; i++) {
                premi(SPACE);
            }
            assertInstanceOf(VistaFinePartita.class, scena.getRoot());
            verificaTesto("Buio totale.");
            pulsante("Nuova partita").fire();
            verificaTesto("TURNO 0");
            verificaTesto("FUSIBILI 0 / 3");
        });
    }

    private void nellaFinestra(Runnable verifica) throws Exception {
        var prova = new FutureTask<Void>(() -> {
            var finestra = new Stage();
            try {
                var database = new GestoreDatabase(cartella.resolve("partita.db"));
                Main.preparaFinestra(finestra, new ArchivioSalvataggiSQLite(database));
                scena = finestra.getScene();
                verifica.run();
            } finally {
                finestra.close();
            }
        }, null);
        Platform.runLater(prova);
        prova.get(10, TimeUnit.SECONDS);
    }

    private void ridimensiona(int larghezza, int altezza) {
        var radice = scena.getRoot();
        radice.applyCss();
        radice.resize(larghezza, altezza);
        radice.layout();
    }

    private void clicSuCasella(Canvas tela, int colonna, int riga) {
        // La pianta dell’atrio contiene 13 colonne e 9 righe.
        var centro = tela.localToScene((colonna + 0.5) * tela.getWidth() / 13,
                (riga + 0.5) * tela.getHeight() / 9);
        var bersaglio = new PickResult(tela, centro.getX(), centro.getY());
        tela.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, centro.getX(), centro.getY(), 0, 0,
                MouseButton.PRIMARY, 1, false, false, false, false,
                false, false, false, false, false, true, bersaglio));
    }

    private void premi(KeyCode... tasti) {
        for (KeyCode tasto : tasti) {
            scena.getRoot().fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", tasto,
                    false, false, false, false));
        }
    }

    private Button pulsante(String testo) {
        return scena.getRoot().lookupAll(".button").stream().map(Button.class::cast)
                .filter(pulsante -> pulsante.getText().contains(testo)).findFirst()
                .orElseThrow(() -> new AssertionError("Pulsante assente: " + testo));
    }

    private void verificaTesto(String atteso) {
        var testi = scena.getRoot().lookupAll(".label").stream().map(Label.class::cast)
                .map(etichetta -> etichetta.getText().replaceAll("\\s+", " ")).toList();
        assertTrue(testi.contains(atteso), () -> "Atteso " + atteso + " fra " + testi);
    }
}
