package com.mycompany.denyutaksi;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class DenyutAksiApp {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        AksiSosialManager manager = new AksiSosialManager();
        boolean berjalan = true;

        while (berjalan) {
            System.out.println("\n================================================================");
            System.out.println("                      PLATFORM DENYUT AKSI                      ");
            System.out.println(manager.getPusatLogistik().getInfoPosko());
            System.out.println("================================================================");
            System.out.println("1. Tambah Partisipan & Catat Kontribusi");
            System.out.println("2. Tampilkan Daftar Partisipan & Program");
            System.out.println("3. Cari Data Partisipan");
            System.out.println("4. Simpan Cadangan Data");
            System.out.println("5. Muat Data Tersimpan");
            System.out.println("6. Lihat Riwayat Kontribusi Terbaru");
            System.out.println("7. Keluar");
            System.out.print("Pilih menu (1-7): ");

            if (!input.hasNextInt()) {
                System.out.println("Peringatan: Masukkan angka 1 sampai 7.");
                input.next();
                continue;
            }
            int pilihan = input.nextInt();
            input.nextLine();

            switch (pilihan) {
                case 1:
                    tambahPartisipanCLI(input, manager);
                    break;
                case 2:
                    tampilkanSemuaCLI(manager);
                    break;
                case 3:
                    cariPartisipanCLI(input, manager);
                    break;
                case 4:
                    simpanDataCLI(manager);
                    break;
                case 5:
                    muatDataCLI(input, manager);
                    break;
                case 6:
                    lihatRiwayatCLI(manager);
                    break;
                case 7:
                    berjalan = false;
                    System.out.println("Terima kasih telah menggunakan Denyut Aksi.");
                    break;
                default:
                    System.out.println("Pilihan menu tidak tersedia. Pilih angka 1 sampai 7.");
            }
        }
        input.close();
    }

    private static void tambahPartisipanCLI(Scanner input, AksiSosialManager manager) {
        System.out.println("\n--- Daftar Program Tersedia ---");
        for (ProgramAksi p : manager.getDaftarProgram().values()) {
            System.out.println(" - " + p.getInfoRingkas());
        }

        ProgramAksi program;
        while (true) {
            System.out.print("Masukkan Kode Program (0 untuk batal): ");
            String kodeInput = input.nextLine().trim();
            if ("0".equals(kodeInput)) {
                System.out.println("Pendaftaran dibatalkan.");
                return;
            }
            try {
                program = manager.cariProgramByKode(kodeInput);
                break;
            } catch (DataTidakDitemukanException ex) {
                System.out.println(ex.getMessage() + " Silakan coba lagi.");
            }
        }

        int jenis;
        while (true) {
            System.out.println("Jenis Partisipasi: 1. Relawan Fisik | 2. Donasi Dana | 3. Donasi Barang");
            System.out.print("Pilih Jenis (1-3): ");
            try {
                jenis = Integer.parseInt(input.nextLine().trim());
                if (jenis >= 1 && jenis <= 3) {
                    break;
                }
                System.out.println("Pilihan harus antara 1 sampai 3.");
            } catch (NumberFormatException ex) {
                System.out.println("Input tidak valid. Masukkan angka 1, 2, atau 3.");
            }
        }

        int idOtomatis = manager.generateIdBaru();

        String nama;
        while (true) {
            System.out.print("Nama Lengkap: ");
            nama = input.nextLine().trim();
            if (nama.length() >= PartisipanAksi.PANJANG_MINIMAL_NAMA) {
                break;
            }
            System.out.println("Nama lengkap minimal " + PartisipanAksi.PANJANG_MINIMAL_NAMA + " karakter.");
        }

        String kontak;
        while (true) {
            System.out.print("Nomor HP / Email: ");
            kontak = input.nextLine().trim();
            if (kontak.matches(PartisipanAksi.POLA_KONTAK)) {
                break;
            }
            System.out.println("Format kontak tidak valid. Gunakan nomor HP (08...) atau email aktif.");
        }

        PartisipanAksi baru;
        if (jenis == 1) {
            String divisi = pilihDivisiCLI(input);
            baru = new RelawanFisik(idOtomatis, nama, kontak, program.getNamaProgram(), divisi);
        } else if (jenis == 2) {
            long nominal;
            while (true) {
                System.out.print("Nominal Donasi (Rp): ");
                String mentah = input.nextLine().replaceAll("[Rp.,\\s]", "");
                try {
                    nominal = Long.parseLong(mentah);
                    if (nominal >= DonasiMateri.DONASI_MINIMAL_RUPIAH) {
                        break;
                    }
                    System.out.println("Nominal donasi minimal Rp"
                            + String.format("%,d", DonasiMateri.DONASI_MINIMAL_RUPIAH) + ".");
                } catch (NumberFormatException ex) {
                    System.out.println("Masukkan nominal angka yang valid (contoh: 50000).");
                }
            }
            baru = new DonasiMateri(idOtomatis, nama, kontak, program.getNamaProgram(), nominal);
        } else {
            String barang;
            while (true) {
                System.out.print("Jenis Barang: ");
                barang = input.nextLine().trim();
                if (!barang.isBlank()) {
                    break;
                }
                System.out.println("Jenis barang tidak boleh kosong.");
            }
            int jumlah;
            while (true) {
                System.out.print("Jumlah Unit: ");
                try {
                    jumlah = Integer.parseInt(input.nextLine().trim());
                    if (jumlah > 0) {
                        break;
                    }
                    System.out.println("Jumlah unit harus lebih dari 0.");
                } catch (NumberFormatException ex) {
                    System.out.println("Masukkan jumlah berupa angka bulat.");
                }
            }
            baru = new DonasiBarang(idOtomatis, nama, kontak, program.getNamaProgram(), barang, jumlah);
        }

        try {
            String struk = manager.tambahPartisipanDanCatat(
                    baru, program.getKodeProgram(), LocalDate.now(), AksiSosialManager.DEFAULT_FILE_LOG);
            System.out.println("\n[BERHASIL DICATAT]\n" + struk);
        } catch (IllegalStateException | DataTidakDitemukanException ex) {
            System.out.println("Pendaftaran ditolak: " + ex.getMessage());
        } catch (IOException ex) {
            System.out.println("Gagal menulis riwayat kontribusi: " + ex.getMessage());
        }
    }

    private static String pilihDivisiCLI(Scanner input) {
        String[] daftarDivisi = {"Tim Lapangan", "Tim Medis", "Tim Logistik", "Tim Dokumentasi"};
        while (true) {
            System.out.println("Pilih Divisi Tugas:");
            for (int i = 0; i < daftarDivisi.length; i++) {
                System.out.println("  " + (i + 1) + ". " + daftarDivisi[i]);
            }
            System.out.print("Pilihan (1-" + daftarDivisi.length + "): ");
            try {
                int pilih = Integer.parseInt(input.nextLine().trim());
                if (pilih >= 1 && pilih <= daftarDivisi.length) {
                    return daftarDivisi[pilih - 1];
                }
                System.out.println("Pilihan divisi harus antara 1 sampai " + daftarDivisi.length + ".");
            } catch (NumberFormatException ex) {
                System.out.println("Input tidak valid. Masukkan angka pilihan divisi.");
            }
        }
    }

    private static void tampilkanSemuaCLI(AksiSosialManager manager) {
        System.out.println("\n--- DAFTAR PROGRAM AKSI ---");
        for (ProgramAksi prog : manager.getDaftarProgram().values()) {
            System.out.println(" - " + prog.getInfoRingkas());
        }
        System.out.println("\n--- DAFTAR PARTISIPAN (" + manager.getDaftarPartisipan().size() + " orang) ---");
        if (manager.getDaftarPartisipan().isEmpty()) {
            System.out.println("Belum ada partisipan yang terdaftar.");
        } else {
            for (PartisipanAksi p : manager.getDaftarPartisipan()) {
                System.out.println(p.getDetailLengkap());
                System.out.println("--------------------------------------------------");
            }
        }
        System.out.printf("Ringkasan: %d Relawan | Dana Terkumpul: Rp%,d | Logistik: %d unit%n",
                manager.hitungJumlahRelawan(),
                manager.hitungTotalDanaTerkumpul(),
                manager.hitungTotalLogistikBarang());
    }

    private static void cariPartisipanCLI(Scanner input, AksiSosialManager manager) {
        while (true) {
            System.out.print("\nMasukkan ID atau Nama/Program yang dicari (0 untuk kembali): ");
            String kunci = input.nextLine().trim();
            if ("0".equals(kunci)) {
                return;
            }
            if (kunci.isEmpty()) {
                System.out.println("Kata kunci pencarian tidak boleh kosong.");
                continue;
            }
            try {
                if (kunci.matches("\\d+")) {
                    PartisipanAksi hasil = manager.cariPartisipan(Integer.parseInt(kunci));
                    System.out.println("\n[DITEMUKAN]");
                    System.out.println(hasil.getDetailLengkap());
                } else {
                    List<PartisipanAksi> hasil = manager.cariPartisipan(kunci);
                    System.out.println("\n[DITEMUKAN " + hasil.size() + " DATA]");
                    for (PartisipanAksi p : hasil) {
                        System.out.println(p.getDetailLengkap());
                        System.out.println("--------------------------------------------------");
                    }
                }
                return;
            } catch (DataTidakDitemukanException ex) {
                System.out.println("Info: " + ex.getMessage() + " Silakan coba lagi.");
            }
        }
    }

    private static void simpanDataCLI(AksiSosialManager manager) {
        try {
            manager.simpanDataKeFile(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
            System.out.println("Sukses: Cadangan data berhasil disimpan ("
                    + manager.getDaftarPartisipan().size() + " partisipan, "
                    + manager.getDaftarProgram().size() + " program).");
        } catch (IOException ex) {
            System.out.println("Gagal menyimpan cadangan data: " + ex.getMessage());
        }
    }

    private static void muatDataCLI(Scanner input, AksiSosialManager manager) {
        File berkas = new File(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
        if (!berkas.exists()) {
            System.out.println("Belum ada cadangan data tersimpan. Jalankan menu 'Simpan Cadangan Data' terlebih dahulu.");
            return;
        }
        System.out.print("Data aktif saat ini akan diganti dengan data cadangan. Lanjutkan? (y/n): ");
        String konfirmasi = input.nextLine().trim().toLowerCase();
        if (!"y".equals(konfirmasi) && !"ya".equals(konfirmasi)) {
            System.out.println("Pemulihan data dibatalkan.");
            return;
        }
        try {
            manager.muatDataDariFile(AksiSosialManager.DEFAULT_FILE_SERIALISASI);
            System.out.println("Sukses: Data tersimpan berhasil dimuat ulang ("
                    + manager.getDaftarPartisipan().size() + " partisipan, "
                    + manager.getDaftarProgram().size() + " program).");
        } catch (IOException | ClassNotFoundException ex) {
            System.out.println("Gagal memuat data tersimpan: " + ex.getMessage());
        }
    }

    private static void lihatRiwayatCLI(AksiSosialManager manager) {
        try {
            List<String> log = manager.bacaLogKontribusiTeks(AksiSosialManager.DEFAULT_FILE_LOG);
            System.out.println("\n--- RIWAYAT KONTRIBUSI TERBARU ---");
            if (log.isEmpty()) {
                System.out.println("Belum ada aktivitas kontribusi yang tercatat.");
                return;
            }
            int batasTampil = 5;
            int indeksMulai = Math.max(0, log.size() - batasTampil);
            int nomor = 1;
            for (int i = log.size() - 1; i >= indeksMulai; i--) {
                System.out.println(" " + (nomor++) + ". " + log.get(i));
            }
            System.out.println("Menampilkan " + (nomor - 1) + " dari " + log.size() + " total aktivitas.");
        } catch (IOException ex) {
            System.out.println("Gagal membaca riwayat kontribusi: " + ex.getMessage());
        }
    }
}