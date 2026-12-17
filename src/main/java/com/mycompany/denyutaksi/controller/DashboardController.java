package com.mycompany.denyutaksi.controller;

import com.mycompany.denyutaksi.view.DialogHelper;
import com.mycompany.denyutaksi.model.ProgramAksi;
import com.mycompany.denyutaksi.model.PartisipanAksi;
import com.mycompany.denyutaksi.model.RelawanFisik;
import com.mycompany.denyutaksi.model.DonasiBarang;
import com.mycompany.denyutaksi.model.DonasiMateri;
import com.mycompany.denyutaksi.model.DataTidakDitemukanException;
import com.mycompany.denyutaksi.model.AksiSosialManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DashboardController {

    private static final String STYLE_NORMAL = "";
    private static final String STYLE_ERROR = "-fx-border-color: #C0392B; -fx-border-width: 1.5; -fx-border-radius: 3;";

    @FXML private Label lblPosko;
    @FXML private Label lblKoordinator;
    @FXML private Label lblDetail1;
    @FXML private Label lblDetail2;
    @FXML private Label lblStatusValidasi;
    @FXML private Label lblStatistik;

    @FXML private ComboBox<String> cmbProgram;
    @FXML private ComboBox<String> cmbDivisi;
    @FXML private RadioButton rbRelawan;
    @FXML private RadioButton rbDana;
    @FXML private RadioButton rbBarang;
    @FXML private TextField txtNama;
    @FXML private TextField txtKontak;
    @FXML private TextField txtDetail1;
    @FXML private TextField txtDetail2;
    @FXML private DatePicker dpTanggal;
    @FXML private TextArea txtCatatan;
    @FXML private CheckBox chkVerifikasi;

    @FXML private TextField txtCari;
    @FXML private ListView<String> listPartisipan;
    @FXML private TextArea areaLog;

    @FXML private Button btnSimpan;
    @FXML private Button btnResetForm;
    @FXML private Button btnFilterJenis;
    @FXML private Button btnTampilSemua;
    @FXML private Button btnDetail;
    @FXML private Button btnUbahCatatan;
    @FXML private Button btnHapus;
    @FXML private Button btnSimpanFile;
    @FXML private Button btnMuatFile;
    @FXML private Button btnLihatProgram;
    @FXML private Button btnLihatRiwayat;
    @FXML private Button btnLogout;

    private ToggleGroup tgJenis;
    private AksiSosialManager manager;
    private Runnable aksiLogout;
    private final List<PartisipanAksi> dataTampil = new ArrayList<>();
    private final ObservableList<String> itemList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        this.tgJenis = new ToggleGroup();
        this.rbRelawan.setToggleGroup(this.tgJenis);
        this.rbDana.setToggleGroup(this.tgJenis);
        this.rbBarang.setToggleGroup(this.tgJenis);
        this.rbRelawan.setSelected(true);

        this.cmbDivisi.getItems().setAll("Tim Lapangan", "Tim Medis", "Tim Logistik", "Tim Dokumentasi");
        this.cmbDivisi.getSelectionModel().selectFirst();
        this.dpTanggal.setValue(LocalDate.now());
        this.listPartisipan.setItems(this.itemList);
    }

    public void initData(AksiSosialManager manager, String username, Runnable aksiLogout) {
        this.manager = manager;
        this.aksiLogout = aksiLogout;
        this.lblPosko.setText(this.manager.getPusatLogistik().getInfoPosko());
        this.lblKoordinator.setText("Koordinator: " + username);

        this.cmbProgram.getItems().clear();
        for (ProgramAksi p : this.manager.getDaftarProgram().values()) {
            this.cmbProgram.getItems().add(p.getKodeProgram() + " - " + p.getNamaProgram());
        }
        this.cmbProgram.getSelectionModel().selectFirst();

        segarkanDaftar(this.manager.getDaftarPartisipan());
        tampilkanProgram();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        bersihkanHighlightError();
        if (event.getSource() == this.rbRelawan) {
            this.lblDetail1.setText("Divisi Tugas");
            this.cmbDivisi.setVisible(true);
            this.cmbDivisi.setManaged(true);
            this.txtDetail1.setVisible(false);
            this.txtDetail1.setManaged(false);
            this.lblDetail2.setVisible(false);
            this.lblDetail2.setManaged(false);
            this.txtDetail2.setVisible(false);
            this.txtDetail2.setManaged(false);
        } else if (event.getSource() == this.rbDana) {
            this.lblDetail1.setText("Nominal (Rp)");
            this.cmbDivisi.setVisible(false);
            this.cmbDivisi.setManaged(false);
            this.txtDetail1.setPromptText("Minimal 10000");
            this.txtDetail1.clear();
            this.txtDetail1.setVisible(true);
            this.txtDetail1.setManaged(true);
            this.lblDetail2.setVisible(false);
            this.lblDetail2.setManaged(false);
            this.txtDetail2.setVisible(false);
            this.txtDetail2.setManaged(false);
        } else if (event.getSource() == this.rbBarang) {
            this.lblDetail1.setText("Jenis Barang");
            this.cmbDivisi.setVisible(false);
            this.cmbDivisi.setManaged(false);
            this.txtDetail1.setPromptText("Contoh: Paket Sembako");
            this.txtDetail1.clear();
            this.txtDetail1.setVisible(true);
            this.txtDetail1.setManaged(true);
            this.lblDetail2.setVisible(true);
            this.lblDetail2.setManaged(true);
            this.txtDetail2.clear();
            this.txtDetail2.setVisible(true);
            this.txtDetail2.setManaged(true);
        }
    }

    @FXML
    private void handleAksiTombol(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber == this.btnSimpan) {
            simpanKontribusi();
        } else if (sumber == this.btnResetForm) {
            if (DialogHelper.konfirmasi("Reset Form", "Kosongkan formulir?", "Semua isian pada form akan direset.")) {
                resetForm();
                tampilkanStatus("Formulir telah direset.", false);
            }
        } else if (sumber == this.btnFilterJenis) {
            bukaDialogFilterJenis();
        } else if (sumber == this.btnTampilSemua) {
            this.txtCari.clear();
            segarkanDaftar(this.manager.getDaftarPartisipan());
            tampilkanStatus("Menampilkan seluruh data partisipan.", false);
        } else if (sumber == this.btnDetail) {
            tampilkanDetailTerpilih();
        } else if (sumber == this.btnUbahCatatan) {
            ubahCatatanTerpilih();
        } else if (sumber == this.btnHapus) {
            hapusTerpilih();
        } else if (sumber == this.btnSimpanFile) {
            simpanDataFile();
        } else if (sumber == this.btnMuatFile) {
            muatDataFile();
        } else if (sumber == this.btnLihatProgram) {
            tampilkanProgram();
        } else if (sumber == this.btnLihatRiwayat) {
            tampilkanRiwayatTerbaru();
        } else if (sumber == this.btnLogout) {
            if (DialogHelper.konfirmasi("Keluar Akun", "Kembali ke halaman login?", "Pastikan perubahan data sudah disimpan.")) {
                if (this.aksiLogout != null) {
                    this.aksiLogout.run();
                }
            }
        }
    }

    @FXML
    private void handleCariKeyReleased(KeyEvent event) {
        String kunci = this.txtCari.getText().trim();
        if (kunci.isEmpty()) {
            segarkanDaftar(this.manager.getDaftarPartisipan());
            return;
        }
        try {
            if (kunci.matches("\\d+")) {
                PartisipanAksi ketemu = this.manager.cariPartisipan(Integer.parseInt(kunci));
                segarkanDaftar(List.of(ketemu));
            } else {
                segarkanDaftar(this.manager.cariPartisipan(kunci));
            }
        } catch (DataTidakDitemukanException | NumberFormatException ex) {
            this.dataTampil.clear();
            this.itemList.clear();
        }
    }

    @FXML
    private void handleCariKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            this.txtCari.clear();
            segarkanDaftar(this.manager.getDaftarPartisipan());
            tampilkanStatus("Pencarian direset (ESC).", false);
        }
    }

    @FXML
    private void handleListMouseClicked(MouseEvent event) {
        if (event.getClickCount() == 2) {
            tampilkanDetailTerpilih();
        }
    }

    @FXML
    private void handleListKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.DELETE) {
            hapusTerpilih();
        }
    }

    private void simpanKontribusi() {
        bersihkanHighlightError();
        try {
            if (this.cmbProgram.getValue() == null) {
                throw new NullPointerException("Program aksi wajib dipilih.");
            }

            String nama = this.txtNama.getText().trim();
            if (nama.isEmpty()) {
                this.txtNama.setStyle(STYLE_ERROR);
                tampilkanStatus("Nama lengkap tidak boleh kosong.", true);
                DialogHelper.tampilkanPeringatan("Validasi Gagal", "Nama Kosong", "Silakan isi nama lengkap partisipan.");
                this.txtNama.requestFocus();
                return;
            }
            if (nama.length() < PartisipanAksi.PANJANG_MINIMAL_NAMA) {
                this.txtNama.setStyle(STYLE_ERROR);
                tampilkanStatus("Nama minimal " + PartisipanAksi.PANJANG_MINIMAL_NAMA + " karakter.", true);
                DialogHelper.tampilkanPeringatan("Validasi Gagal", "Nama Terlalu Pendek", "Masukkan minimal " + PartisipanAksi.PANJANG_MINIMAL_NAMA + " karakter.");
                this.txtNama.requestFocus();
                return;
            }

            String kontak = this.txtKontak.getText().trim();
            if (kontak.isEmpty() || !kontak.matches(PartisipanAksi.POLA_KONTAK)) {
                this.txtKontak.setStyle(STYLE_ERROR);
                tampilkanStatus("Format HP (08...) atau email tidak valid.", true);
                DialogHelper.tampilkanPeringatan("Validasi Gagal", "Kontak Tidak Valid", "Gunakan nomor HP (08xxxxxxxx) atau alamat email yang valid.");
                this.txtKontak.requestFocus();
                return;
            }

            LocalDate tanggal = this.dpTanggal.getValue();
            if (tanggal == null || tanggal.isAfter(LocalDate.now())) {
                this.dpTanggal.setStyle(STYLE_ERROR);
                tampilkanStatus("Tanggal wajib diisi dan tidak boleh di masa depan.", true);
                DialogHelper.tampilkanPeringatan("Validasi Gagal", "Tanggal Tidak Valid", "Pilih tanggal yang valid (maksimal hari ini).");
                return;
            }

            if (!this.chkVerifikasi.isSelected()) {
                tampilkanStatus("Centang konfirmasi data terlebih dahulu.", true);
                DialogHelper.tampilkanPeringatan("Validasi Gagal", "Belum Dikonfirmasi", "Centang kotak persetujuan bahwa data sudah benar.");
                return;
            }

            String kodeProgram = this.cmbProgram.getValue().split(" - ")[0].trim();
            ProgramAksi program = this.manager.cariProgramByKode(kodeProgram);
            int idBaru = this.manager.generateIdBaru();

            PartisipanAksi baru;
            if (this.rbRelawan.isSelected()) {
                baru = new RelawanFisik(idBaru, nama, kontak, program.getNamaProgram(), this.cmbDivisi.getValue());
            } else if (this.rbDana.isSelected()) {
                String teksNominal = this.txtDetail1.getText().replaceAll("[Rp.,\\s]", "");
                if (teksNominal.isEmpty()) {
                    this.txtDetail1.setStyle(STYLE_ERROR);
                    tampilkanStatus("Nominal donasi wajib diisi.", true);
                    DialogHelper.tampilkanPeringatan("Validasi Gagal", "Nominal Kosong", "Masukkan nominal donasi minimal Rp10.000.");
                    this.txtDetail1.requestFocus();
                    return;
                }
                long nominal = Long.parseLong(teksNominal);
                if (nominal < DonasiMateri.DONASI_MINIMAL_RUPIAH) {
                    this.txtDetail1.setStyle(STYLE_ERROR);
                    tampilkanStatus("Nominal donasi minimal Rp10.000.", true);
                    DialogHelper.tampilkanPeringatan("Validasi Gagal", "Nominal Kurang", "Donasi dana minimal Rp10.000.");
                    this.txtDetail1.requestFocus();
                    return;
                }
                baru = new DonasiMateri(idBaru, nama, kontak, program.getNamaProgram(), nominal);
            } else {
                String jenisBarang = this.txtDetail1.getText().trim();
                if (jenisBarang.isEmpty()) {
                    this.txtDetail1.setStyle(STYLE_ERROR);
                    tampilkanStatus("Jenis barang wajib diisi.", true);
                    DialogHelper.tampilkanPeringatan("Validasi Gagal", "Jenis Barang Kosong", "Contoh: Paket Sembako.");
                    this.txtDetail1.requestFocus();
                    return;
                }
                String teksJumlah = this.txtDetail2.getText().trim();
                if (teksJumlah.isEmpty()) {
                    this.txtDetail2.setStyle(STYLE_ERROR);
                    tampilkanStatus("Jumlah unit wajib diisi.", true);
                    DialogHelper.tampilkanPeringatan("Validasi Gagal", "Jumlah Kosong", "Masukkan jumlah unit barang (> 0).");
                    this.txtDetail2.requestFocus();
                    return;
                }
                int jumlah = Integer.parseInt(teksJumlah);
                if (jumlah <= 0) {
                    this.txtDetail2.setStyle(STYLE_ERROR);
                    tampilkanStatus("Jumlah unit harus lebih dari 0.", true);
                    DialogHelper.tampilkanPeringatan("Validasi Gagal", "Jumlah Tidak Valid", "Jumlah unit harus berupa angka positif.");
                    this.txtDetail2.requestFocus();
                    return;
                }
                baru = new DonasiBarang(idBaru, nama, kontak, program.getNamaProgram(), jenisBarang, jumlah);
            }

            baru.setTanggalDaftar(tanggal);
            baru.setCatatan(this.txtCatatan.getText());
            baru.setTerverifikasi(true);

            this.manager.tambahPartisipanDanCatat(baru, kodeProgram, tanggal, AksiSosialManager.DEFAULT_FILE_LOG);
            segarkanDaftar(this.manager.getDaftarPartisipan());
            tampilkanProgram();
            resetForm();

            String pesanSukses = String.format("Data %s (#%03d) berhasil dicatat.", baru.getNama(), baru.getId());
            tampilkanStatus(pesanSukses, false);
            DialogHelper.tampilkanInfo("Berhasil", "Kontribusi Tercatat", pesanSukses);
        } catch (NumberFormatException ex) {
            this.txtDetail1.setStyle(STYLE_ERROR);
            this.txtDetail2.setStyle(STYLE_ERROR);
            tampilkanStatus("Format angka tidak valid.", true);
            DialogHelper.tampilkanError("Kesalahan Format", "Input Angka Tidak Valid", "Pastikan nominal atau jumlah unit hanya berisi angka.");
        } catch (NullPointerException | IllegalArgumentException | IllegalStateException | DataTidakDitemukanException | IOException ex) {
            tampilkanStatus(ex.getMessage(), true);
            DialogHelper.tampilkanError("Terjadi Kesalahan", "Gagal Menyimpan Data", ex.getMessage());
        }
    }

    private void tampilkanDetailTerpilih() {
        PartisipanAksi terpilih = ambilTerpilih();
        if (terpilih == null) {
            DialogHelper.tampilkanPeringatan("Belum Dipilih", "Tidak Ada Item", "Pilih salah satu partisipan dari daftar terlebih dahulu.");
            return;
        }
        DialogHelper.tampilkanInfo("Detail Partisipan", String.format("Data #%03d - %s", terpilih.getId(), terpilih.getNama()), terpilih.getDetailLengkap());
    }

    private void ubahCatatanTerpilih() {
        PartisipanAksi terpilih = ambilTerpilih();
        if (terpilih == null) {
            DialogHelper.tampilkanPeringatan("Belum Dipilih", "Tidak Ada Item", "Pilih partisipan yang ingin diubah catatannya.");
            return;
        }
        Optional<String> hasil = DialogHelper.inputTeks(
                "Ubah Catatan",
                "Catatan untuk " + terpilih.getNama(),
                "Masukkan catatan baru:",
                terpilih.getCatatan().equals("-") ? "" : terpilih.getCatatan()
        );
        hasil.ifPresent(catatanBaru -> {
            terpilih.setCatatan(catatanBaru);
            segarkanDaftar(this.manager.getDaftarPartisipan());
            tampilkanStatus("Catatan berhasil diperbarui.", false);
            DialogHelper.tampilkanInfo("Berhasil", "Catatan Diperbarui", "Catatan untuk " + terpilih.getNama() + " telah disimpan.");
        });
    }

    private void hapusTerpilih() {
        PartisipanAksi terpilih = ambilTerpilih();
        if (terpilih == null) {
            DialogHelper.tampilkanPeringatan("Belum Dipilih", "Tidak Ada Item", "Pilih partisipan yang ingin dihapus.");
            return;
        }
        boolean yakin = DialogHelper.konfirmasi(
                "Konfirmasi Hapus",
                "Hapus data " + terpilih.getNama() + "?",
                String.format("Data #%03d akan dihapus dari daftar aktif.", terpilih.getId())
        );
        if (!yakin) {
            return;
        }
        try {
            this.manager.hapusPartisipan(terpilih.getId());
            segarkanDaftar(this.manager.getDaftarPartisipan());
            tampilkanStatus("Data " + terpilih.getNama() + " dihapus.", false);
            DialogHelper.tampilkanInfo("Terhapus", "Data Dihapus", "Partisipan " + terpilih.getNama() + " berhasil dihapus.");
        } catch (DataTidakDitemukanException ex) {
            DialogHelper.tampilkanError("Gagal Menghapus", "Data Tidak Ditemukan", ex.getMessage());
        }
    }

    private void bukaDialogFilterJenis() {
        List<String> opsi = List.of("Semua", "Relawan Fisik", "Donasi Dana", "Donasi Barang");
        Optional<String> hasil = DialogHelper.pilihOpsi(
                "Filter Jenis Partisipan",
                "Pilih Kategori Tampilan",
                "Tampilkan jenis:",
                opsi,
                "Semua"
        );
        hasil.ifPresent(pilihan -> {
            if ("Semua".equals(pilihan)) {
                segarkanDaftar(this.manager.getDaftarPartisipan());
                return;
            }
            List<PartisipanAksi> tersaring = new ArrayList<>();
            for (PartisipanAksi p : this.manager.getDaftarPartisipan()) {
                if ("Relawan Fisik".equals(pilihan) && p instanceof RelawanFisik) {
                    tersaring.add(p);
                } else if ("Donasi Dana".equals(pilihan) && p instanceof DonasiMateri) {
                    tersaring.add(p);
                } else if ("Donasi Barang".equals(pilihan) && p instanceof DonasiBarang) {
                    tersaring.add(p);
                }
            }
            segarkanDaftar(tersaring);
            tampilkanStatus("Menampilkan filter: " + pilihan + " (" + tersaring.size() + " data).", false);
        });
    }

    private void simpanDataFile() {
        try {
            this.manager.simpanDataKeFile(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
            tampilkanStatus("Cadangan data berhasil disimpan.", false);
            DialogHelper.tampilkanInfo("Tersimpan", "Cadangan Data Berhasil", "Seluruh data telah disimpan ke berkas cadangan.");
        } catch (IOException ex) {
            DialogHelper.tampilkanError("Gagal Simpan", "Kesalahan I/O", ex.getMessage());
        }
    }

    private void muatDataFile() {
        File berkas = new File(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
        if (!berkas.exists()) {
            DialogHelper.tampilkanPeringatan("Tidak Ditemukan", "Belum Ada Cadangan", "Belum ada berkas cadangan data yang tersimpan.");
            return;
        }
        try {
            this.manager.muatDataDariFile(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
            segarkanDaftar(this.manager.getDaftarPartisipan());
            tampilkanProgram();
            tampilkanStatus("Data cadangan berhasil dimuat.", false);
            DialogHelper.tampilkanInfo("Berhasil", "Data Dimuat Ulang", "Seluruh data tersimpan berhasil dipulihkan.");
        } catch (IOException | ClassNotFoundException ex) {
            DialogHelper.tampilkanError("Gagal Muat", "Kesalahan Pembacaan", ex.getMessage());
        }
    }

    private void tampilkanProgram() {
        StringBuilder sb = new StringBuilder("--- DAFTAR PROGRAM AKSI ---\n\n");
        for (ProgramAksi p : this.manager.getDaftarProgram().values()) {
            sb.append(" - ").append(p.getInfoRingkas()).append("\n");
        }
        this.areaLog.setText(sb.toString());
    }

    private void tampilkanRiwayatTerbaru() {
        try {
            List<String> log = this.manager.bacaLogKontribusiTeks(AksiSosialManager.DEFAULT_FILE_LOG);
            if (log.isEmpty()) {
                this.areaLog.setText("Belum ada aktivitas kontribusi yang tercatat.");
                return;
            }
            StringBuilder sb = new StringBuilder("--- RIWAYAT KONTRIBUSI TERBARU ---\n\n");
            int mulai = Math.max(0, log.size() - 5);
            int nomor = 1;
            for (int i = log.size() - 1; i >= mulai; i--) {
                sb.append(nomor++).append(". ").append(log.get(i)).append("\n");
            }
            this.areaLog.setText(sb.toString());
        } catch (IOException ex) {
            DialogHelper.tampilkanError("Gagal Baca Log", "Kesalahan I/O", ex.getMessage());
        }
    }

    private void segarkanDaftar(List<PartisipanAksi> daftar) {
        this.dataTampil.clear();
        this.itemList.clear();
        for (PartisipanAksi p : daftar) {
            this.dataTampil.add(p);
            String status = p.isTerverifikasi() ? "Terverifikasi" : "Aktif";
            this.itemList.add(String.format("[#%03d] %s | %s | %s", p.getId(), p.getNama(), p.getNamaProgram(), status));
        }
        this.lblStatistik.setText(String.format(
                "Total Partisipan: %d | Relawan: %d | Dana Terkumpul: Rp%,d | Logistik: %d unit",
                this.manager.getDaftarPartisipan().size(),
                this.manager.hitungJumlahRelawan(),
                this.manager.hitungTotalDanaTerkumpul(),
                this.manager.hitungTotalLogistikBarang()
        ));
    }

    private PartisipanAksi ambilTerpilih() {
        int idx = this.listPartisipan.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= this.dataTampil.size()) {
            return null;
        }
        return this.dataTampil.get(idx);
    }

    private void resetForm() {
        this.txtNama.clear();
        this.txtKontak.clear();
        this.txtDetail1.clear();
        this.txtDetail2.clear();
        this.txtCatatan.clear();
        this.dpTanggal.setValue(LocalDate.now());
        this.chkVerifikasi.setSelected(false);
        this.rbRelawan.setSelected(true);
        handlePilihJenis(new ActionEvent(this.rbRelawan, null));
        bersihkanHighlightError();
    }

    private void bersihkanHighlightError() {
        this.txtNama.setStyle(STYLE_NORMAL);
        this.txtKontak.setStyle(STYLE_NORMAL);
        this.txtDetail1.setStyle(STYLE_NORMAL);
        this.txtDetail2.setStyle(STYLE_NORMAL);
        this.dpTanggal.setStyle(STYLE_NORMAL);
    }

    private void tampilkanStatus(String pesan, boolean error) {
        this.lblStatusValidasi.setText(pesan);
        this.lblStatusValidasi.setStyle(error
                ? "-fx-text-fill: #C0392B; -fx-font-size: 12px; -fx-font-weight: bold;"
                : "-fx-text-fill: #1E8449; -fx-font-size: 12px; -fx-font-weight: bold;");
    }
}