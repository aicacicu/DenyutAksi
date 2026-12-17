package com.mycompany.denyutaksi.model;

public class DonasiBarang extends PartisipanAksi implements SertifikatRelawan {
    private static final long serialVersionUID = 1L;

    private String jenisBarang;
    private int jumlahBarang;

    public DonasiBarang(int id, String nama, String kontak, String namaProgram,
                        String jenisBarang, int jumlahBarang) {
        super(id, nama, kontak, namaProgram);
        setJenisBarang(jenisBarang);
        setJumlahBarang(jumlahBarang);
    }

    public String getJenisBarang() {
        return this.jenisBarang;
    }

    public final void setJenisBarang(String jenisBarang) {
        if (jenisBarang == null || jenisBarang.isBlank()) {
            throw new IllegalArgumentException("Jenis barang logistik tidak boleh kosong.");
        }
        this.jenisBarang = jenisBarang.trim();
    }

    public int getJumlahBarang() {
        return this.jumlahBarang;
    }

    public final void setJumlahBarang(int jumlahBarang) {
        if (jumlahBarang <= 0) {
            throw new IllegalArgumentException("Jumlah barang logistik harus lebih dari 0.");
        }
        this.jumlahBarang = jumlahBarang;
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Donasi Logistik #%03d] %s | %d %s | Program: %s",
                getId(), getNama(), this.jumlahBarang, this.jenisBarang, getNamaProgram());
    }

    @Override
    public String caraPartisipasi() {
        return "Menyerahkan bantuan logistik berupa " + this.jumlahBarang + " unit " + this.jenisBarang + ".";
    }

    @Override
    public String hitungTargetAksi() {
        return "Pemeriksaan kelayakan, penyortiran, dan distribusi "
                + this.jumlahBarang + " unit " + this.jenisBarang + ".";
    }

    @Override
    public String cetakSertifikat() {
        return "[Piagam Donatur Logistik] Apresiasi diterbitkan untuk " + getNama()
                + " (" + this.jumlahBarang + " " + this.jenisBarang + ").";
    }
}