package com.mycompany.denyutaksi.test;

import com.mycompany.denyutaksi.model.AksiSosialManager;
import com.mycompany.denyutaksi.model.DataTidakDitemukanException;
import com.mycompany.denyutaksi.model.DonasiBarang;
import com.mycompany.denyutaksi.model.DonasiMateri;
import com.mycompany.denyutaksi.model.PartisipanAksi;
import com.mycompany.denyutaksi.model.RelawanFisik;

import java.io.File;

public class ModelTest {

    public static void main(String[] args) throws Exception {
        ujiTambahDataValid();
        ujiValidasiInputSalah();
        ujiDataTidakDitemukan();
        ujiEnkapsulasiList();
        ujiFileIoSerialisasi();
        System.out.println("SEMUA PENGUJIAN MODEL BERHASIL [PASS]");
    }

    private static void ujiTambahDataValid() throws Exception {
        AksiSosialManager manager = new AksiSosialManager();
        int jumlahAwal = manager.getDaftarPartisipan().size();
        int idBaru = manager.generateIdBaru();

        PartisipanAksi relawan = new RelawanFisik(idBaru, "Budi Santoso", "081234567899", "Cek Kesehatan Warga", "Tim Medis");
        manager.tambahPartisipan(relawan);
        assert manager.getDaftarPartisipan().size() == jumlahAwal + 1 : "Jumlah partisipan harus bertambah 1";
        assert manager.cariPartisipan(idBaru).getNama().equals("Budi Santoso") : "Nama relawan tidak sesuai";

        int idDonasi = manager.generateIdBaru();
        manager.tambahPartisipan(new DonasiMateri(idDonasi, "Siti Aminah", "siti@mail.com", "Bantuan Panti Asuhan", 100000L));
        int idBarang = manager.generateIdBaru();
        manager.tambahPartisipan(new DonasiBarang(idBarang, "Raka Pratama", "085712345678", "Pembagian Sembako", "Beras", 10));

        assert manager.hitungTotalDanaTerkumpul() >= 100000L : "Total dana harus bertambah";
        assert manager.hitungTotalLogistikBarang() >= 10 : "Total logistik harus bertambah";
        System.out.println("[PASS] ujiTambahDataValid");
    }

    private static void ujiValidasiInputSalah() {
        boolean gagalKontak = false;
        try {
            new DonasiMateri(50, "Andi", "bukan-kontak", "Bantuan Panti Asuhan", 50000L);
        } catch (IllegalArgumentException ex) {
            gagalKontak = true;
        }
        assert gagalKontak : "Format kontak salah harus melempar IllegalArgumentException";

        boolean gagalNominal = false;
        try {
            new DonasiMateri(51, "Andi", "081234567890", "Bantuan Panti Asuhan", 5000L);
        } catch (IllegalArgumentException ex) {
            gagalNominal = true;
        }
        assert gagalNominal : "Nominal di bawah Rp10.000 harus ditolak";
        System.out.println("[PASS] ujiValidasiInputSalah");
    }

    private static void ujiDataTidakDitemukan() {
        AksiSosialManager manager = new AksiSosialManager();
        boolean tertangkap = false;
        try {
            manager.cariPartisipan(999);
        } catch (DataTidakDitemukanException ex) {
            tertangkap = true;
        }
        assert tertangkap : "ID tidak terdaftar harus melempar DataTidakDitemukanException";
        System.out.println("[PASS] ujiDataTidakDitemukan");
    }

    private static void ujiEnkapsulasiList() {
        AksiSosialManager manager = new AksiSosialManager();
        boolean terkunci = false;
        try {
            manager.getDaftarPartisipan().add(
                    new DonasiMateri(77, "Tes", "081234567890", "Bantuan Panti Asuhan", 20000L)
            );
        } catch (UnsupportedOperationException ex) {
            terkunci = true;
        }
        assert terkunci : "getDaftarPartisipan() wajib bersifat read-only";
        System.out.println("[PASS] ujiEnkapsulasiList");
    }

    private static void ujiFileIoSerialisasi() throws Exception {
        String fileUji = "test_denyutaksi_temp.ser";
        AksiSosialManager sumber = new AksiSosialManager();
        int idBaru = sumber.generateIdBaru();
        sumber.tambahPartisipan(new DonasiMateri(idBaru, "Citra Dewi", "citra@mail.com", "Bantuan Panti Asuhan", 250000L));
        sumber.simpanDataKeFile(fileUji);

        AksiSosialManager tujuan = new AksiSosialManager();
        tujuan.muatDataDariFile(fileUji);
        assert tujuan.cariPartisipan(idBaru).getNama().equals("Citra Dewi") : "Data hasil muat ulang harus sama";

        File f = new File(fileUji);
        if (f.exists()) {
            f.delete();
        }
        System.out.println("[PASS] ujiFileIoSerialisasi");
    }
}