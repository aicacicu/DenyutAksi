package com.mycompany.denyutaksi.model;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class PartisipanAksi implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int ID_MINIMAL = 1;
    public static final int PANJANG_MINIMAL_NAMA = 3;
    public static final String POLA_KONTAK = "^(08\\d{8,11}|[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,})$";

    public static int totalPartisipan = 0;

    private int id;
    private String nama;
    private String kontak;
    private String namaProgram;
    private LocalDate tanggalDaftar;
    private String catatan = "-";
    private boolean terverifikasi = false;

    public PartisipanAksi(int id, String nama, String kontak, String namaProgram) {
        setId(id);
        setNama(nama);
        setKontak(kontak);
        setNamaProgram(namaProgram);
        this.tanggalDaftar = LocalDate.now();
        totalPartisipan++;
    }

    public int getId() {
        return this.id;
    }

    public final void setId(int id) {
        if (id < ID_MINIMAL) {
            throw new IllegalArgumentException("ID partisipan minimal " + ID_MINIMAL + ".");
        }
        this.id = id;
    }

    public String getNama() {
        return this.nama;
    }

    public final void setNama(String nama) {
        if (nama == null || nama.trim().length() < PANJANG_MINIMAL_NAMA) {
            throw new IllegalArgumentException("Nama lengkap minimal " + PANJANG_MINIMAL_NAMA + " karakter.");
        }
        this.nama = nama.trim();
    }

    public String getKontak() {
        return this.kontak;
    }

    public final void setKontak(String kontak) {
        if (kontak == null || !kontak.trim().matches(POLA_KONTAK)) {
            throw new IllegalArgumentException("Kontak harus berupa nomor HP (08xxxxxxxx) atau email valid.");
        }
        this.kontak = kontak.trim();
    }

    public String getNamaProgram() {
        return this.namaProgram;
    }

    public final void setNamaProgram(String namaProgram) {
        if (namaProgram == null || namaProgram.isBlank()) {
            throw new IllegalArgumentException("Nama program aksi tidak boleh kosong.");
        }
        this.namaProgram = namaProgram.trim();
    }

    public LocalDate getTanggalDaftar() {
        return this.tanggalDaftar;
    }

    public void setTanggalDaftar(LocalDate tanggalDaftar) {
        if (tanggalDaftar == null) {
            throw new IllegalArgumentException("Tanggal daftar wajib diisi.");
        }
        if (tanggalDaftar.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal daftar tidak boleh melebihi hari ini.");
        }
        this.tanggalDaftar = tanggalDaftar;
    }

    public String getCatatan() {
        return (this.catatan == null || this.catatan.isBlank()) ? "-" : this.catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = (catatan == null || catatan.isBlank()) ? "-" : catatan.trim();
    }

    public boolean isTerverifikasi() {
        return this.terverifikasi;
    }

    public void setTerverifikasi(boolean terverifikasi) {
        this.terverifikasi = terverifikasi;
    }

    public void tampilkanInfo() {
        System.out.printf("ID: %03d | Nama: %-16s | Program: %s%n",
                this.id, this.nama, this.namaProgram);
    }

    public String getInfoTeks() {
        String status = this.terverifikasi ? "Terverifikasi" : "Menunggu Verifikasi";
        return String.format("[#%03d] %s | Program: %s | %s",
                this.id, this.nama, this.namaProgram, status);
    }

    public String getDetailLengkap() {
        String tgl = (this.tanggalDaftar != null) ? this.tanggalDaftar.toString() : "-";
        return getInfoTeks()
                + "\nKontak         : " + this.kontak
                + "\nTanggal Daftar : " + tgl
                + "\nAktivitas      : " + caraPartisipasi()
                + "\nTarget Aksi    : " + hitungTargetAksi()
                + "\nCatatan        : " + getCatatan();
    }

    public String caraPartisipasi() {
        return "Mengikuti program aksi sosial secara umum.";
    }

    public abstract String hitungTargetAksi();
}