package it.unicam.cs.mpgc.rpg125946;

import it.unicam.cs.mpgc.rpg125946.controller.ControlloreGioco;
import it.unicam.cs.mpgc.rpg125946.controller.ControlloreInventario;
import it.unicam.cs.mpgc.rpg125946.controller.ControlloreMenu;
import it.unicam.cs.mpgc.rpg125946.model.combat.CalcolatoreDanno;
import it.unicam.cs.mpgc.rpg125946.model.game.FabbricaPartita;
import it.unicam.cs.mpgc.rpg125946.model.map.Visibilita;
import it.unicam.cs.mpgc.rpg125946.persistence.ArchivioSalvataggi;
import it.unicam.cs.mpgc.rpg125946.persistence.ArchivioSalvataggiSQLite;
import it.unicam.cs.mpgc.rpg125946.persistence.database.GestoreDatabase;
import it.unicam.cs.mpgc.rpg125946.view.VistaGiocoJavaFX;
import javafx.application.Application;
import javafx.stage.Stage;

import java.nio.file.Path;

public final class Main extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage finestra) {
        var file = Path.of(System.getProperty("user.home"), ".terrifier", "partita.db");
        var archivio = new ArchivioSalvataggiSQLite(new GestoreDatabase(file));
        preparaFinestra(finestra, archivio);
        finestra.show();
    }

    static void preparaFinestra(Stage finestra, ArchivioSalvataggi archivio) {
        var vista = new VistaGiocoJavaFX(finestra);
        var fabbrica = new FabbricaPartita(CalcolatoreDanno.standard());
        var gioco = new ControlloreGioco(vista, archivio, new ControlloreInventario(), new Visibilita());
        var menu = new ControlloreMenu(vista, fabbrica, archivio, gioco::avvia);

        vista.configuraMenu(menu::nuovaPartita, menu::caricaPartita);
        vista.configuraPartita(gioco::esegui, gioco::salva, gioco::tornaAlMenu, gioco::haModificheNonSalvate);
        vista.mostraMenu();
    }
}
