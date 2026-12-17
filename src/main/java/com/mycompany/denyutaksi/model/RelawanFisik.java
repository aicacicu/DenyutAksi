package com.mycompany.denyutaksi.model;

public class RelawanFisik extends PartisipanAksi implements SertifikatRelawan, VerifikasiData {
    private static final long serialVersionUID = 1L;
    public static final int SHIFT_STANDAR_JAM = 8;

    private String divisiTugas;
    private int durasiShiftJam;

    public RelawanFisik(int id, String nama, String kontak, String namaProgram, String divisiTugas) {
        this(id, nama, kontak, namaProgram, divisiTugas, SHIFT_STANDAR_JAM);
    }

    public RelawanFisik(int id, String nama, String kontak, String namaProgram,
                        String divisiTugas, int durasiShiftJam) {
        super(id, nama, kontak, namaProgram);
        setDivisiTugas(divisiTugas);
        setDurasiShiftJam(durasiShiftJam);
    }

    public String getDivisiTugas() {
        return this.divisiTugas;
    }

    public final void setDivisiTugas(String divisiTugas) {
        if (divisiTugas == null || divisiTugas.isBlank()) {
            throw new IllegalArgumentException("Divisi tugas relawan tidak boleh kosong.");
        }
        this.divisiTugas = divisiTugas.trim();
    }

    public int getDurasiShiftJam() {
        return this.durasiShiftJam;
    }

    public final void setDurasiShiftJam(int durasiShiftJam) {
        if (durasiShiftJam <= 0 || durasiShiftJam > 24) {
            throw new IllegalArgumentException("Durasi shift relawan harus antara 1 hingga 24 jam.");
        }
        this.durasiShiftJam = durasiShiftJam;
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Relawan #%03d] %s | Divisi: %s (%d jam) | Program: %s",
                getId(), getNama(), this.divisiTugas, this.durasiShiftJam, getNamaProgram());
    }

    @Override
    public String caraPartisipasi() {
        return "Bertugas langsung di lapangan pada divisi " + this.divisiTugas + ".";
    }

    @Override
    public String hitungTargetAksi() {
        return "Menyelesaikan " + this.durasiShiftJam + " jam kerja lapangan dan laporan dokumentasi.";
    }

    @Override
    public String cetakSertifikat() {
        return "[E-Sertifikat Relawan] Diterbitkan untuk " + getNama()
                + " atas dedikasi di divisi " + this.divisiTugas + ".";
    }

    @Override
    public String verifikasiBerkas() {
        setTerverifikasi(true);
        return "[Verifikasi Relawan] KTP dan surat kesediaan relawan " + getNama() + " telah valid.";
    }
}