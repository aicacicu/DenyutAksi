# DenyutAksi — Platform Aksi Sosial & Logistik (JavaFX MVC)

Aplikasi desktop berbasis JavaFX untuk mengelola data relawan fisik, donasi dana, dan donasi logistik barang menggunakan prinsip **Separation of Concerns (SoC)**, arsitektur **Model-View-Controller (MVC)**, validasi berlapis, dialog interaktif, serta persistensi **File I/O** (`.ser` dan `.txt`).

## Arsitektur Paket (MVC)

- `com.mycompany.denyutaksi` — Titik masuk aplikasi (`Launcher`, `DenyutAksiApp`) untuk inisialisasi Model, pemuatan FXML non-statis, *Dependency Injection*, dan shortcut `Ctrl+S`.
- `com.mycompany.denyutaksi.model` — Kelas domain, interface, exception bisnis, serta pengelola data dan File I/O (`PartisipanAksi`, `RelawanFisik`, `DonasiMateri`, `DonasiBarang`, `ProgramAksi`, `PusatLogistik`, `CatatanKontribusi`, `SertifikatRelawan`, `VerifikasiData`, `DataTidakDitemukanException`, `AksiSosialManager`).
- `com.mycompany.denyutaksi.view` — Utilitas dialog UI (`DialogHelper`) serta tampilan deklaratif FXML pada `src/main/resources/fxml/` (`LoginView.fxml`, `DashboardView.fxml`).
- `com.mycompany.denyutaksi.controller` — Pengendali interaksi pengguna, validasi input, penanganan event, dan sinkronisasi View (`LoginController`, `DashboardController`).
- `com.mycompany.denyutaksi.test` — Pengujian unit dan integrasi lapisan Model tanpa GUI (`ModelTest`).

## Prasyarat Sistem

- Java Development Kit (JDK) 17
- JavaFX 21 (dikelola otomatis melalui Maven)
- Apache Maven / Apache NetBeans IDE

## Cara Menjalankan Aplikasi & Pengujian

1. Build proyek di NetBeans: klik kanan `DenyutAksi` → **Build** (atau `mvn javafx:run`).
2. Jalankan aplikasi melalui `Launcher.java` (**Run File**).
3. Login default koordinator: username `admin`, kata sandi `aksi123`.
4. Jalankan pengujian Model melalui `ModelTest.java` dengan VM Options `-ea` (*Enable Assertions*).
