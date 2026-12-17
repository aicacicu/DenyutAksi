package com.mycompany.denyutaksi;

import com.mycompany.denyutaksi.controller.DashboardController;
import com.mycompany.denyutaksi.controller.LoginController;
import com.mycompany.denyutaksi.model.AksiSosialManager;
import com.mycompany.denyutaksi.view.DialogHelper;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class DenyutAksiApp extends Application {

    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";
    private static final String JUDUL_LOGIN = "Denyut Aksi - Login Koordinator";
    private static final String JUDUL_DASHBOARD = "Denyut Aksi - Dashboard Utama";

    private final AksiSosialManager manager = new AksiSosialManager();
    private Stage stageUtama;

    @Override
    public void start(Stage primaryStage) {
        this.stageUtama = primaryStage;
        this.stageUtama.setOnCloseRequest(event -> {
            boolean yakin = DialogHelper.konfirmasi(
                    "Keluar Aplikasi",
                    "Tutup Denyut Aksi?",
                    "Data akan disimpan otomatis sebelum aplikasi ditutup."
            );
            if (!yakin) {
                event.consume();
                return;
            }
            simpanDataOtomatis();
        });

        tampilkanHalamanLogin();
        this.stageUtama.show();
    }

    public void tampilkanHalamanLogin() {
        try {
            URL lokasiFxml = getClass().getResource(PATH_LOGIN_FXML);
            if (lokasiFxml == null) {
                throw new IOException("File " + PATH_LOGIN_FXML + " tidak ditemukan.");
            }
            FXMLLoader loader = new FXMLLoader(lokasiFxml);
            Parent rootLogin = loader.load();

            LoginController controller = loader.getController();
            controller.setOnLoginSukses(this::tampilkanHalamanDashboard);

            Scene sceneLogin = new Scene(rootLogin, 440, 340);
            this.stageUtama.setTitle(JUDUL_LOGIN);
            this.stageUtama.setScene(sceneLogin);
            this.stageUtama.setResizable(false);
            this.stageUtama.setMinWidth(440);
            this.stageUtama.setMinHeight(340);
            this.stageUtama.centerOnScreen();
        } catch (IOException | NullPointerException ex) {
            DialogHelper.tampilkanError("Gagal Memuat Login", "Kesalahan FXML", ex.getMessage());
        }
    }

    public void tampilkanHalamanDashboard(String username) {
        try {
            URL lokasiFxml = getClass().getResource(PATH_DASHBOARD_FXML);
            if (lokasiFxml == null) {
                throw new IOException("File " + PATH_DASHBOARD_FXML + " tidak ditemukan.");
            }
            FXMLLoader loader = new FXMLLoader(lokasiFxml);
            Parent rootDashboard = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(this.manager, username, this::tampilkanHalamanLogin);

            Scene sceneDashboard = new Scene(rootDashboard, 1040, 660);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    this::simpanDataOtomatis
            );

            this.stageUtama.setTitle(JUDUL_DASHBOARD);
            this.stageUtama.setScene(sceneDashboard);
            this.stageUtama.setResizable(true);
            this.stageUtama.setMinWidth(960);
            this.stageUtama.setMinHeight(600);
            this.stageUtama.centerOnScreen();
        } catch (IOException | NullPointerException ex) {
            DialogHelper.tampilkanError("Gagal Memuat Dashboard", "Kesalahan FXML", ex.getMessage());
        }
    }

    private void simpanDataOtomatis() {
        try {
            this.manager.simpanDataKeFile(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
        } catch (IOException ex) {
            DialogHelper.tampilkanError("Gagal Menyimpan", "Kesalahan I/O", ex.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}