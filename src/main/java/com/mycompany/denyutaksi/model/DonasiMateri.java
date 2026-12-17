package com.mycompany.denyutaksi.model;

public class DonasiMateri extends PartisipanAksi implements VerifikasiData {
    private static final long serialVersionUID = 1L;
    public static final int DONASI_MINIMAL_RUPIAH = 10000;

    private long jumlahDonasi;

    public DonasiMateri(int id, String nama, String kontak, String namaProgram, long jumlahDonasi) {
        super(id, nama, kontak, namaProgram);
        setJumlahDonasi(jumlahDonasi);
    }

    public long getJumlahDonasi() {
        return this.jumlahDonasi;
    }

    public final void setJumlahDonasi(long jumlahDonasi) {
        if (jumlahDonasi < DONASI_MINIMAL_RUPIAH) {
            throw new IllegalArgumentException(
                    "Nominal donasi minimal Rp" + String.format("%,d", DONASI_MINIMAL_RUPIAH) + ".");
        }
        this.jumlahDonasi = jumlahDonasi;
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Donasi Dana #%03d] %s | Rp%,d | Program: %s",
                getId(), getNama(), this.jumlahDonasi, getNamaProgram());
    }

    @Override
    public String caraPartisipasi() {
        return "Menyalurkan donasi dana sebesar Rp" + String.format("%,d", this.jumlahDonasi) + ".";
    }

    @Override
    public String hitungTargetAksi() {
        return "Validasi pencairan dana Rp" + String.format("%,d", this.jumlahDonasi) + " agar 100% tersalurkan.";
    }

    @Override
    public String verifikasiBerkas() {
        setTerverifikasi(true);
        return "[Verifikasi Dana] Bukti transfer Rp" + String.format("%,d", this.jumlahDonasi)
                + " dari " + getNama() + " telah terkonfirmasi.";
    }
}