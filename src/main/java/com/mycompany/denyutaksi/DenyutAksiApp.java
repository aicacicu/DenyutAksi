package com.mycompany.denyutaksi;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class DenyutAksiApp extends Application {

    private final AksiSosialManager manager = new AksiSosialManager();

    private Stage stageUtama;
    private Scene sceneLogin;

    @Override
    public void start(Stage primaryStage) {
        this.stageUtama = primaryStage;
        this.sceneLogin = buatSceneLogin();

        this.stageUtama.setTitle("Denyut Aksi - Login Koordinator");
        this.stageUtama.setScene(this.sceneLogin);
        this.stageUtama.setResizable(false);
        this.stageUtama.centerOnScreen();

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
            try {
                this.manager.simpanDataKeFile(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
            } catch (IOException ex) {
                DialogHelper.tampilkanError("Gagal Menyimpan", "Kesalahan saat keluar", ex.getMessage());
            }
        });

        this.stageUtama.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(14);
        rootLogin.setPadding(new Insets(28));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #F4F7F9; -fx-font-family: 'Poppins';");

        VBox kartuLogin = new VBox(12);
        kartuLogin.setPadding(new Insets(24));
        kartuLogin.setMaxWidth(360);
        kartuLogin.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #DCE4EC; -fx-border-radius: 8;");

        Label lblJudul = new Label("DENYUT AKSI");
        lblJudul.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1B4F72;");
        Label lblSubjudul = new Label("Portal Koordinator Aksi Sosial & Logistik");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #5D6D7E;");

        GridPane formLogin = new GridPane();
        formLogin.setHgap(10);
        formLogin.setVgap(10);

        Label lblUser = new Label("Username");
        TextField txtUser = new TextField();
        txtUser.setPromptText("admin");

        Label lblPass = new Label("Kata Sandi");
        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("aksi123");

        formLogin.add(lblUser, 0, 0);
        formLogin.add(txtUser, 1, 0);
        formLogin.add(lblPass, 0, 1);
        formLogin.add(txtPass, 1, 1);

        Label lblInfoLogin = new Label("");
        lblInfoLogin.setStyle("-fx-text-fill: #C0392B; -fx-font-size: 12px;");

        Button btnReset = new Button("Bersihkan");
        btnReset.setStyle("-fx-background-color: #EAEDED; -fx-text-fill: #2C3E50;");

        Button btnMasuk = new Button("Masuk");
        btnMasuk.setStyle("-fx-background-color: #1F618D; -fx-text-fill: #FFFFFF; -fx-font-weight: bold;");

        HBox barisTombol = new HBox(10, btnReset, btnMasuk);
        barisTombol.setAlignment(Pos.CENTER_RIGHT);

        Runnable aksiLogin = () -> {
            String user = txtUser.getText().trim();
            String pass = txtPass.getText();
            if (user.isEmpty() || pass.isEmpty()) {
                lblInfoLogin.setText("Username dan kata sandi wajib diisi.");
                DialogHelper.tampilkanPeringatan("Validasi Login", "Kolom Kosong", "Isi username dan kata sandi terlebih dahulu.");
                return;
            }
            if ("admin".equals(user) && "aksi123".equals(pass)) {
                lblInfoLogin.setText("");
                txtPass.clear();
                bukaDashboardFxml(user);
            } else {
                lblInfoLogin.setText("Username atau kata sandi salah.");
                DialogHelper.tampilkanError("Login Gagal", "Kredensial Salah", "Gunakan username 'admin' dan kata sandi 'aksi123'.");
            }
        };

        btnMasuk.setOnAction(e -> aksiLogin.run());
        txtPass.setOnAction(e -> aksiLogin.run());
        btnReset.setOnAction(e -> {
            txtUser.clear();
            txtPass.clear();
            lblInfoLogin.setText("");
            txtUser.requestFocus();
        });

        kartuLogin.getChildren().addAll(lblJudul, lblSubjudul, formLogin, lblInfoLogin, barisTombol);
        Label lblPetunjuk = new Label("Login default: admin / aksi123");
        lblPetunjuk.setStyle("-fx-font-size: 11px; -fx-text-fill: #7F8C8D;");

        rootLogin.getChildren().addAll(kartuLogin, lblPetunjuk);
        return new Scene(rootLogin, 440, 340);
    }

    private void bukaDashboardFxml(String username) {
        try {
            URL lokasiFxml = getClass().getResource("/com/mycompany/denyutaksi/DashboardView.fxml");
            if (lokasiFxml == null) {
                throw new IOException("File DashboardView.fxml tidak ditemukan di resources/com/mycompany/denyutaksi/.");
            }
            FXMLLoader loader = new FXMLLoader(lokasiFxml);
            Parent rootDashboard = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(this.manager, username, this::pindahKeLogin);

            Scene sceneDashboard = new Scene(rootDashboard, 1040, 660);
            this.stageUtama.setTitle("Denyut Aksi - Dashboard Utama");
            this.stageUtama.setScene(sceneDashboard);
            this.stageUtama.setResizable(true);
            this.stageUtama.setMinWidth(960);
            this.stageUtama.setMinHeight(600);
            this.stageUtama.centerOnScreen();
        } catch (IOException | NullPointerException ex) {
            DialogHelper.tampilkanError("Gagal Memuat Dashboard", "Kesalahan Pemuatan FXML", ex.getMessage());
        }
    }

    private void pindahKeLogin() {
        this.stageUtama.setTitle("Denyut Aksi - Login Koordinator");
        this.stageUtama.setScene(this.sceneLogin);
        this.stageUtama.setResizable(false);
        this.stageUtama.setMinWidth(440);
        this.stageUtama.setMinHeight(340);
        this.stageUtama.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}