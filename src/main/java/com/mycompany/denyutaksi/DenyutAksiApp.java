package com.mycompany.denyutaksi;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class DenyutAksiApp extends Application {

    private final AksiSosialManager manager = new AksiSosialManager();

    private Stage stageUtama;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblKoordinator;
    private Label lblStatusPesan;
    private Label lblStatistik;
    private TextArea areaTampilan;

    @Override
    public void start(Stage primaryStage) {
        this.stageUtama = primaryStage;
        this.sceneLogin = buatSceneLogin();
        this.sceneDashboard = buatSceneDashboard();

        this.stageUtama.setTitle("Denyut Aksi - Login Koordinator");
        this.stageUtama.setScene(this.sceneLogin);
        this.stageUtama.setResizable(false);
        this.stageUtama.centerOnScreen();

        this.stageUtama.setOnCloseRequest(event -> {
            try {
                this.manager.simpanDataKeFile(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
            } catch (IOException ignored) {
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

        pasangEfekHover(btnMasuk, "#1F618D", "#154360");
        pasangEfekHover(btnReset, "#EAEDED", "#D5DBDB");

        HBox barisTombol = new HBox(10, btnReset, btnMasuk);
        barisTombol.setAlignment(Pos.CENTER_RIGHT);

        Runnable aksiLogin = () -> {
            String user = txtUser.getText().trim();
            String pass = txtPass.getText();
            if ("admin".equals(user) && "aksi123".equals(pass)) {
                lblInfoLogin.setText("");
                txtPass.clear();
                this.lblKoordinator.setText("Koordinator: " + user);
                segarkanDaftarTeks(this.manager.getDaftarPartisipan());
                pindahKeDashboard();
            } else {
                lblInfoLogin.setText("Username atau kata sandi salah (admin / aksi123).");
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

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();
        rootDashboard.setStyle("-fx-background-color: #F4F7F9; -fx-font-family: 'Poppins';");

        VBox header = new VBox(4);
        header.setPadding(new Insets(14, 20, 14, 20));
        header.setStyle("-fx-background-color: #1B4F72;");

        Label lblApp = new Label("PLATFORM DENYUT AKSI");
        lblApp.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        Label lblPosko = new Label(this.manager.getPusatLogistik().getInfoPosko());
        lblPosko.setStyle("-fx-font-size: 12px; -fx-text-fill: #D6EAF8;");

        this.lblKoordinator = new Label("Koordinator: admin");
        this.lblKoordinator.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #F9E79F;");

        Button btnLogout = new Button("Keluar");
        btnLogout.setStyle("-fx-background-color: #C0392B; -fx-text-fill: #FFFFFF; -fx-font-weight: bold;");
        pasangEfekHover(btnLogout, "#C0392B", "#922B21");
        btnLogout.setOnAction(e -> pindahKeLogin());

        Region spacerHeader = new Region();
        HBox.setHgrow(spacerHeader, Priority.ALWAYS);

        VBox kiriHeader = new VBox(2, lblApp, lblPosko);
        HBox barisHeader = new HBox(12, kiriHeader, spacerHeader, this.lblKoordinator, btnLogout);
        barisHeader.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().add(barisHeader);
        rootDashboard.setTop(header);

        VBox panelForm = new VBox(12);
        panelForm.setPadding(new Insets(16));
        panelForm.setPrefWidth(360);
        panelForm.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #DCE4EC; -fx-border-width: 0 1 0 0;");

        Label lblFormJudul = new Label("Tambah Partisipan & Kontribusi");
        lblFormJudul.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1B4F72;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);

        ComboBox<String> cmbProgram = new ComboBox<>();
        for (ProgramAksi p : this.manager.getDaftarProgram().values()) {
            cmbProgram.getItems().add(p.getKodeProgram() + " - " + p.getNamaProgram());
        }
        cmbProgram.getSelectionModel().selectFirst();
        cmbProgram.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> cmbJenis = new ComboBox<>();
        cmbJenis.getItems().addAll("Relawan Fisik", "Donasi Dana", "Donasi Barang");
        cmbJenis.getSelectionModel().selectFirst();
        cmbJenis.setMaxWidth(Double.MAX_VALUE);

        TextField txtNama = new TextField();
        txtNama.setPromptText("Nama lengkap");

        TextField txtKontak = new TextField();
        txtKontak.setPromptText("08xxxxxxxx atau email");

        Label lblDetail1 = new Label("Divisi Tugas");
        ComboBox<String> cmbDivisi = new ComboBox<>();
        cmbDivisi.getItems().addAll("Tim Lapangan", "Tim Medis", "Tim Logistik", "Tim Dokumentasi");
        cmbDivisi.getSelectionModel().selectFirst();
        cmbDivisi.setMaxWidth(Double.MAX_VALUE);

        TextField txtDetail1 = new TextField();
        txtDetail1.setVisible(false);
        txtDetail1.setManaged(false);

        Label lblDetail2 = new Label("Jumlah Unit");
        lblDetail2.setVisible(false);
        lblDetail2.setManaged(false);
        TextField txtDetail2 = new TextField();
        txtDetail2.setPromptText("Angka > 0");
        txtDetail2.setVisible(false);
        txtDetail2.setManaged(false);

        cmbJenis.setOnAction(e -> {
            String jenisTerpilih = cmbJenis.getValue();
            if ("Relawan Fisik".equals(jenisTerpilih)) {
                lblDetail1.setText("Divisi Tugas");
                cmbDivisi.setVisible(true);
                cmbDivisi.setManaged(true);
                txtDetail1.setVisible(false);
                txtDetail1.setManaged(false);
                lblDetail2.setVisible(false);
                lblDetail2.setManaged(false);
                txtDetail2.setVisible(false);
                txtDetail2.setManaged(false);
            } else if ("Donasi Dana".equals(jenisTerpilih)) {
                lblDetail1.setText("Nominal (Rp)");
                cmbDivisi.setVisible(false);
                cmbDivisi.setManaged(false);
                txtDetail1.setPromptText("Minimal 10000");
                txtDetail1.clear();
                txtDetail1.setVisible(true);
                txtDetail1.setManaged(true);
                lblDetail2.setVisible(false);
                lblDetail2.setManaged(false);
                txtDetail2.setVisible(false);
                txtDetail2.setManaged(false);
            } else {
                lblDetail1.setText("Jenis Barang");
                cmbDivisi.setVisible(false);
                cmbDivisi.setManaged(false);
                txtDetail1.setPromptText("Contoh: Paket Sembako");
                txtDetail1.clear();
                txtDetail1.setVisible(true);
                txtDetail1.setManaged(true);
                lblDetail2.setVisible(true);
                lblDetail2.setManaged(true);
                txtDetail2.clear();
                txtDetail2.setVisible(true);
                txtDetail2.setManaged(true);
            }
        });

        gridForm.add(new Label("Program Aksi"), 0, 0);
        gridForm.add(cmbProgram, 1, 0);
        gridForm.add(new Label("Jenis"), 0, 1);
        gridForm.add(cmbJenis, 1, 1);
        gridForm.add(new Label("Nama Lengkap"), 0, 2);
        gridForm.add(txtNama, 1, 2);
        gridForm.add(new Label("HP / Email"), 0, 3);
        gridForm.add(txtKontak, 1, 3);
        gridForm.add(lblDetail1, 0, 4);
        gridForm.add(cmbDivisi, 1, 4);
        gridForm.add(txtDetail1, 1, 4);
        gridForm.add(lblDetail2, 0, 5);
        gridForm.add(txtDetail2, 1, 5);

        Button btnSimpan = new Button("Tambah & Catat Kontribusi");
        btnSimpan.setMaxWidth(Double.MAX_VALUE);
        btnSimpan.setStyle("-fx-background-color: #27AE60; -fx-text-fill: #FFFFFF; -fx-font-weight: bold;");
        pasangEfekHover(btnSimpan, "#27AE60", "#1E8449");

        this.lblStatusPesan = new Label("Siap menerima input.");
        this.lblStatusPesan.setWrapText(true);
        this.lblStatusPesan.setStyle("-fx-text-fill: #2C3E50; -fx-font-size: 12px;");

        btnSimpan.setOnAction(e -> {
            try {
                String kodeProgram = cmbProgram.getValue().split(" - ")[0].trim();
                ProgramAksi program = this.manager.cariProgramByKode(kodeProgram);
                int idBaru = this.manager.generateIdBaru();
                String nama = txtNama.getText();
                String kontak = txtKontak.getText();
                String jenis = cmbJenis.getValue();

                PartisipanAksi baru;
                if ("Relawan Fisik".equals(jenis)) {
                    baru = new RelawanFisik(idBaru, nama, kontak, program.getNamaProgram(), cmbDivisi.getValue());
                } else if ("Donasi Dana".equals(jenis)) {
                    long nominal = Long.parseLong(txtDetail1.getText().replaceAll("[Rp.,\\s]", ""));
                    baru = new DonasiMateri(idBaru, nama, kontak, program.getNamaProgram(), nominal);
                } else {
                    int jumlah = Integer.parseInt(txtDetail2.getText().trim());
                    baru = new DonasiBarang(idBaru, nama, kontak, program.getNamaProgram(), txtDetail1.getText(), jumlah);
                }

                this.manager.tambahPartisipanDanCatat(baru, kodeProgram, LocalDate.now(), AksiSosialManager.DEFAULT_FILE_LOG);
                segarkanDaftarTeks(this.manager.getDaftarPartisipan());
                txtNama.clear();
                txtKontak.clear();
                txtDetail1.clear();
                txtDetail2.clear();
                tampilkanStatus("Berhasil mencatat " + baru.getNama() + String.format(" (#%03d).", baru.getId()), false);
            } catch (NumberFormatException ex) {
                tampilkanStatus("Input angka tidak valid. Periksa nominal atau jumlah unit.", true);
            } catch (IllegalArgumentException | IllegalStateException | DataTidakDitemukanException | IOException ex) {
                tampilkanStatus(ex.getMessage(), true);
            }
        });

        panelForm.getChildren().addAll(lblFormJudul, gridForm, btnSimpan, this.lblStatusPesan);
        rootDashboard.setLeft(panelForm);

        VBox panelTengah = new VBox(10);
        panelTengah.setPadding(new Insets(16));

        TextField txtCari = new TextField();
        txtCari.setPromptText("Ketik ID atau Nama/Program untuk mencari (ESC untuk reset)...");
        HBox.setHgrow(txtCari, Priority.ALWAYS);

        Button btnSemua = new Button("Tampilkan Semua");
        pasangEfekHover(btnSemua, "#EAEDED", "#D5DBDB");

        HBox barCari = new HBox(8, txtCari, btnSemua);
        barCari.setAlignment(Pos.CENTER_LEFT);

        this.areaTampilan = new TextArea();
        this.areaTampilan.setEditable(false);
        this.areaTampilan.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;");
        VBox.setVgrow(this.areaTampilan, Priority.ALWAYS);

        txtCari.setOnKeyReleased(e -> {
            String kunci = txtCari.getText().trim();
            if (kunci.isEmpty()) {
                segarkanDaftarTeks(this.manager.getDaftarPartisipan());
                return;
            }
            try {
                if (kunci.matches("\\d+")) {
                    PartisipanAksi ketemu = this.manager.cariPartisipan(Integer.parseInt(kunci));
                    segarkanDaftarTeks(List.of(ketemu));
                } else {
                    segarkanDaftarTeks(this.manager.cariPartisipan(kunci));
                }
            } catch (DataTidakDitemukanException ex) {
                this.areaTampilan.setText(ex.getMessage());
            }
        });

        txtCari.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                txtCari.clear();
                segarkanDaftarTeks(this.manager.getDaftarPartisipan());
                tampilkanStatus("Pencarian direset.", false);
            }
        });

        btnSemua.setOnAction(e -> {
            txtCari.clear();
            segarkanDaftarTeks(this.manager.getDaftarPartisipan());
        });

        this.areaTampilan.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                tampilkanProgramKeArea();
                tampilkanStatus("Menampilkan daftar Program Aksi (klik 2x). Klik 'Tampilkan Semua' untuk kembali.", false);
            }
        });

        Button btnSimpanFile = new Button("Simpan Cadangan Data");
        btnSimpanFile.setStyle("-fx-background-color: #1F618D; -fx-text-fill: #FFFFFF;");
        pasangEfekHover(btnSimpanFile, "#1F618D", "#154360");

        Button btnMuatFile = new Button("Muat Data Tersimpan");
        Button btnRiwayat = new Button("Lihat Riwayat Kontribusi Terbaru");

        btnSimpanFile.setOnAction(e -> {
            try {
                this.manager.simpanDataKeFile(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
                tampilkanStatus("Cadangan data berhasil disimpan.", false);
            } catch (IOException ex) {
                tampilkanStatus("Gagal menyimpan data: " + ex.getMessage(), true);
            }
        });

        btnMuatFile.setOnAction(e -> {
            File berkas = new File(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
            if (!berkas.exists()) {
                tampilkanStatus("Belum ada cadangan data tersimpan.", true);
                return;
            }
            try {
                this.manager.muatDataDariFile(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
                segarkanDaftarTeks(this.manager.getDaftarPartisipan());
                tampilkanStatus("Data tersimpan berhasil dimuat ulang.", false);
            } catch (IOException | ClassNotFoundException ex) {
                tampilkanStatus("Gagal memuat data: " + ex.getMessage(), true);
            }
        });

        btnRiwayat.setOnAction(e -> tampilkanRiwayatTerbaruKeArea());

        HBox barFileIO = new HBox(8, btnSimpanFile, btnMuatFile, btnRiwayat);
        barFileIO.setAlignment(Pos.CENTER_LEFT);

        Label lblHint = new Label("Daftar Partisipan (Klik 2x pada area teks untuk melihat progres Program Aksi):");
        lblHint.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2C3E50;");

        panelTengah.getChildren().addAll(barCari, lblHint, this.areaTampilan, barFileIO);
        rootDashboard.setCenter(panelTengah);

        this.lblStatistik = new Label();
        this.lblStatistik.setStyle("-fx-font-weight: bold; -fx-text-fill: #1B4F72;");
        HBox statusBar = new HBox(this.lblStatistik);
        statusBar.setPadding(new Insets(10, 20, 10, 20));
        statusBar.setStyle("-fx-background-color: #EAECEE; -fx-border-color: #D5D8DC; -fx-border-width: 1 0 0 0;");
        rootDashboard.setBottom(statusBar);

        segarkanDaftarTeks(this.manager.getDaftarPartisipan());
        return new Scene(rootDashboard, 980, 620);
    }

    private void pindahKeDashboard() {
        this.stageUtama.setTitle("Denyut Aksi - Dashboard Utama");
        this.stageUtama.setScene(this.sceneDashboard);
        this.stageUtama.setResizable(true);
        this.stageUtama.setMinWidth(900);
        this.stageUtama.setMinHeight(580);
        this.stageUtama.centerOnScreen();
    }

    private void pindahKeLogin() {
        this.stageUtama.setTitle("Denyut Aksi - Login Koordinator");
        this.stageUtama.setScene(this.sceneLogin);
        this.stageUtama.setResizable(false);
        this.stageUtama.setMinWidth(440);
        this.stageUtama.setMinHeight(340);
        this.stageUtama.centerOnScreen();
    }

    private void segarkanDaftarTeks(List<PartisipanAksi> daftar) {
        StringBuilder sb = new StringBuilder();
        for (PartisipanAksi p : daftar) {
            sb.append(p.getDetailLengkap()).append("\n");
            sb.append("------------------------------------------------------------\n");
        }
        this.areaTampilan.setText(sb.toString());
        this.lblStatistik.setText(String.format(
                "Total Partisipan: %d | Relawan: %d | Dana Terkumpul: Rp%,d | Logistik: %d unit",
                this.manager.getDaftarPartisipan().size(),
                this.manager.hitungJumlahRelawan(),
                this.manager.hitungTotalDanaTerkumpul(),
                this.manager.hitungTotalLogistikBarang()
        ));
    }

    private void tampilkanProgramKeArea() {
        StringBuilder sb = new StringBuilder("--- DAFTAR PROGRAM AKSI ---\n\n");
        for (ProgramAksi p : this.manager.getDaftarProgram().values()) {
            sb.append(" - ").append(p.getInfoRingkas()).append("\n");
        }
        this.areaTampilan.setText(sb.toString());
    }

    private void tampilkanRiwayatTerbaruKeArea() {
        try {
            List<String> log = this.manager.bacaLogKontribusiTeks(AksiSosialManager.DEFAULT_FILE_LOG);
            if (log.isEmpty()) {
                this.areaTampilan.setText("Belum ada aktivitas kontribusi yang tercatat.");
                return;
            }
            StringBuilder sb = new StringBuilder("--- RIWAYAT KONTRIBUSI TERBARU ---\n\n");
            int batas = 5;
            int mulai = Math.max(0, log.size() - batas);
            int nomor = 1;
            for (int i = log.size() - 1; i >= mulai; i--) {
                sb.append(nomor++).append(". ").append(log.get(i)).append("\n");
            }
            this.areaTampilan.setText(sb.toString());
        } catch (IOException ex) {
            tampilkanStatus("Gagal membaca riwayat: " + ex.getMessage(), true);
        }
    }

    private void tampilkanStatus(String pesan, boolean error) {
        this.lblStatusPesan.setText(pesan);
        this.lblStatusPesan.setStyle(error
                ? "-fx-text-fill: #C0392B; -fx-font-size: 12px; -fx-font-weight: bold;"
                : "-fx-text-fill: #1E8449; -fx-font-size: 12px; -fx-font-weight: bold;");
    }

    private void pasangEfekHover(Button tombol, String warnaNormal, String warnaHover) {
        String styleDasar = tombol.getStyle();
        tombol.setOnMouseEntered(e -> tombol.setStyle(styleDasar.replace(warnaNormal, warnaHover)));
        tombol.setOnMouseExited(e -> tombol.setStyle(styleDasar));
    }

    public static void main(String[] args) {
        launch(args);
    }
}