package com.mycompany.denyutaksi.model;

import java.io.Serializable;

public class ProgramAksi implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String POLA_KODE = "^AKSI-\\d{3}$";

    private final String kodeProgram;
    private String namaProgram;
    private String lokasi;
    private long targetDana;
    private long danaTerkumpul;
    private int kuotaRelawan;
    private int relawanTerdaftar;

    public ProgramAksi(String kodeProgram, String namaProgram, String lokasi,
                       long targetDana, int kuotaRelawan) {
        if (kodeProgram == null || !kodeProgram.trim().matches(POLA_KODE)) {
            throw new IllegalArgumentException("Kode program harus berformat AKSI-XXX (contoh: AKSI-001).");
        }
        if (namaProgram == null || namaProgram.isBlank()) {
            throw new IllegalArgumentException("Nama program aksi tidak boleh kosong.");
        }
        if (lokasi == null || lokasi.isBlank()) {
            throw new IllegalArgumentException("Lokasi program aksi tidak boleh kosong.");
        }
        if (targetDana < 0 || kuotaRelawan <= 0) {
            throw new IllegalArgumentException("Target dana tidak boleh negatif dan kuota relawan minimal 1.");
        }
        this.kodeProgram = kodeProgram.trim();
        this.namaProgram = namaProgram.trim();
        this.lokasi = lokasi.trim();
        this.targetDana = targetDana;
        this.kuotaRelawan = kuotaRelawan;
        this.danaTerkumpul = 0;
        this.relawanTerdaftar = 0;
    }

    public String getKodeProgram() {
        return this.kodeProgram;
    }

    public String getNamaProgram() {
        return this.namaProgram;
    }

    public String getLokasi() {
        return this.lokasi;
    }

    public long getTargetDana() {
        return this.targetDana;
    }

    public long getDanaTerkumpul() {
        return this.danaTerkumpul;
    }

    public int getKuotaRelawan() {
        return this.kuotaRelawan;
    }

    public int getRelawanTerdaftar() {
        return this.relawanTerdaftar;
    }

    public void tambahDanaTerkumpul(long nominal) {
        if (nominal > 0) {
            this.danaTerkumpul += nominal;
        }
    }

    public void tambahRelawanTerdaftar() {
        if (this.relawanTerdaftar >= this.kuotaRelawan) {
            throw new IllegalStateException("Kuota relawan untuk program " + this.namaProgram + " sudah penuh.");
        }
        this.relawanTerdaftar++;
    }

    public String getInfoRingkas() {
        return String.format("[%s] %s (%s) | Dana: Rp%,d / Rp%,d | Relawan: %d/%d",
                this.kodeProgram, this.namaProgram, this.lokasi,
                this.danaTerkumpul, this.targetDana,
                this.relawanTerdaftar, this.kuotaRelawan);
    }
}