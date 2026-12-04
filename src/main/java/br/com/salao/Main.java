package br.com.salao;

import br.com.salao.controller.Alertas;
import br.com.salao.dao.JpaUtil;
import br.com.salao.service.BackupService;
import br.com.salao.service.CatalogoInicial;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import br.com.salao.util.Pastas;

public class Main extends Application {
    public static final String CSS = "/style.css";

    @Override
    public void start(Stage stage) {
        Thread.setDefaultUncaughtExceptionHandler((thread, erro) -> Platform.runLater(() -> Alertas.erro(erro)));
        try {
            JpaUtil.iniciar(Pastas.dados());
            CatalogoInicial.semearSeVazio();
            CatalogoInicial.semearProfissionais();
            tentarBackup();

            Parent raiz = new FXMLLoader(getClass().getResource("/view/principal.fxml")).load();
            Scene cena = new Scene(raiz, 1180, 760);
            cena.getStylesheets().add(getClass().getResource(CSS).toExternalForm());

            stage.setTitle("Agenda do Salão");
            stage.setMinWidth(380);
            stage.setMinHeight(560);
            stage.setScene(cena);
            stage.show();
        } catch (Exception e) {
            Alertas.erro(e);
            Platform.exit();
        }
    }

    @Override
    public void stop() {
        tentarBackup();
        JpaUtil.fechar();
    }

    /** Cópia de segurança automática ao abrir e ao fechar o sistema. */
    private void tentarBackup() {
        try {
            BackupService.fazerBackup();
        } catch (RuntimeException e) {
            System.err.println("Backup automático falhou: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
