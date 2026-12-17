package com.mycompany.denyutaksi.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class AksiSosialManager {
    public static final String DEFAULT_FILE_SERIALISASI = "denyutaksi_data.ser";
    public static final String DEFAULT_FILE_LOG = CatatanKontribusi.DEFAULT_FILE_LOG;

    private final PusatLogistik pusatLogistik;
    private final List<PartisipanAksi> daftarPartisipan;
    private final Map<String, ProgramAksi> daftarProgram;

    public AksiSosialManager() {
        this.pusatLogistik = new PusatLogistik(
                "Posko Utama Denyut Aksi",
                "Jl. Kemerdekaan No. 45, Bandar Lampung",
                500
        );
        this.daftarPartisipan = new ArrayList<>();
        this.daftarProgram = new HashMap<>();
        inisialisasiDataAwal();
    }

    private void inisialisasiDataAwal() {
        PartisipanAksi.totalPartisipan = 0;

        ProgramAksi p1 = new ProgramAksi("AKSI-001", "Cek Kesehatan Warga", "Way Kanan", 10_000_000L, 15);
        ProgramAksi p2 = new ProgramAksi("AKSI-002", "Bantuan Panti Asuhan", "Bandar Lampung", 15_000_000L, 10);
        ProgramAksi p3 = new ProgramAksi("AKSI-003", "Pembagian Sembako", "Lampung Selatan", 8_000_000L, 20);

        this.daftarProgram.put(p1.getKodeProgram(), p1);
        this.daftarProgram.put(p2.getKodeProgram(), p2);
        this.daftarProgram.put(p3.getKodeProgram(), p3);

        RelawanFisik r1 = new RelawanFisik(1, "Aisyah", "081234567890", "Cek Kesehatan Warga", "Tim Lapangan", 8);
        DonasiMateri d1 = new DonasiMateri(2, "Arsel", "arsel@denyutaksi.org", "Bantuan Panti Asuhan", 500_000L);
        DonasiBarang b1 = new DonasiBarang(3, "Nad", "082198765432", "Pembagian Sembako", "Paket Sembako", 50);

        File fileLog = new File(DEFAULT_FILE_LOG);
        if (!fileLog.exists()) {
            try {
                CatatanKontribusi.catatKontribusi(r1, p1, LocalDate.now(), DEFAULT_FILE_LOG);
                CatatanKontribusi.catatKontribusi(d1, p2, LocalDate.now(), DEFAULT_FILE_LOG);
                CatatanKontribusi.catatKontribusi(b1, p3, LocalDate.now(), DEFAULT_FILE_LOG);
            } catch (IOException ex) {
                p1.tambahRelawanTerdaftar();
                p2.tambahDanaTerkumpul(d1.getJumlahDonasi());
            }
        } else {
            p1.tambahRelawanTerdaftar();
            p2.tambahDanaTerkumpul(d1.getJumlahDonasi());
        }

        this.daftarPartisipan.add(r1);
        this.daftarPartisipan.add(d1);
        this.daftarPartisipan.add(b1);
    }

    public PusatLogistik getPusatLogistik() {
        return this.pusatLogistik;
    }

    public List<PartisipanAksi> getDaftarPartisipan() {
        return Collections.unmodifiableList(this.daftarPartisipan);
    }

    public Map<String, ProgramAksi> getDaftarProgram() {
        return Collections.unmodifiableMap(this.daftarProgram);
    }

    public int generateIdBaru() {
        int idTertinggi = 0;
        for (PartisipanAksi p : this.daftarPartisipan) {
            if (p.getId() > idTertinggi) {
                idTertinggi = p.getId();
            }
        }
        return idTertinggi + 1;
    }

    public void tambahProgram(ProgramAksi program) {
        if (program == null) {
            throw new IllegalArgumentException("Objek program tidak boleh null.");
        }
        if (this.daftarProgram.containsKey(program.getKodeProgram())) {
            throw new IllegalArgumentException("Kode program " + program.getKodeProgram() + " sudah terdaftar.");
        }
        this.daftarProgram.put(program.getKodeProgram(), program);
    }

    public ProgramAksi cariProgramByKode(String kodeProgram) throws DataTidakDitemukanException {
        if (kodeProgram == null) {
            throw new DataTidakDitemukanException("Kode program tidak boleh kosong.");
        }
        String kodeNormal = kodeProgram.trim().toUpperCase();
        if (!this.daftarProgram.containsKey(kodeNormal)) {
            throw new DataTidakDitemukanException("Program dengan kode '" + kodeProgram.trim() + "' tidak ditemukan.");
        }
        return this.daftarProgram.get(kodeNormal);
    }

    public ProgramAksi cariProgramByNama(String namaProgram) {
        if (namaProgram == null) {
            return null;
        }
        for (ProgramAksi program : this.daftarProgram.values()) {
            if (program.getNamaProgram().equalsIgnoreCase(namaProgram.trim())) {
                return program;
            }
        }
        return null;
    }

    public void tambahPartisipan(PartisipanAksi partisipan) {
        if (partisipan == null) {
            throw new IllegalArgumentException("Objek partisipan tidak boleh null.");
        }
        for (PartisipanAksi p : this.daftarPartisipan) {
            if (p.getId() == partisipan.getId()) {
                throw new IllegalArgumentException(
                        String.format("ID partisipan #%03d sudah terdaftar. Gunakan ID lain.", partisipan.getId()));
            }
        }
        this.daftarPartisipan.add(partisipan);
    }

    public String tambahPartisipanDanCatat(PartisipanAksi partisipan, String kodeProgram,
                                           LocalDate tanggal, String pathLog)
            throws DataTidakDitemukanException, IOException {
        ProgramAksi program = cariProgramByKode(kodeProgram);
        tambahPartisipan(partisipan);
        try {
            return CatatanKontribusi.catatKontribusi(partisipan, program, tanggal, pathLog);
        } catch (IllegalStateException | IOException ex) {
            this.daftarPartisipan.remove(partisipan);
            if (PartisipanAksi.totalPartisipan > 0) {
                PartisipanAksi.totalPartisipan--;
            }
            throw ex;
        }
    }

    public PartisipanAksi hapusPartisipan(int id) throws DataTidakDitemukanException {
        PartisipanAksi target = cariPartisipan(id);
        this.daftarPartisipan.remove(target);
        if (PartisipanAksi.totalPartisipan > 0) {
            PartisipanAksi.totalPartisipan--;
        }
        return target;
    }

    public PartisipanAksi cariPartisipan(int id) throws DataTidakDitemukanException {
        for (PartisipanAksi p : this.daftarPartisipan) {
            if (p.getId() == id) {
                return p;
            }
        }
        throw new DataTidakDitemukanException(String.format("Partisipan dengan ID #%03d tidak ditemukan.", id));
    }

    public List<PartisipanAksi> cariPartisipan(String kataKunci) throws DataTidakDitemukanException {
        if (kataKunci == null || kataKunci.isBlank()) {
            throw new DataTidakDitemukanException("Kata kunci pencarian tidak boleh kosong.");
        }
        String query = kataKunci.trim().toLowerCase();
        List<PartisipanAksi> hasil = new ArrayList<>();
        for (PartisipanAksi p : this.daftarPartisipan) {
            if (p.getNama().toLowerCase().contains(query)
                    || p.getNamaProgram().toLowerCase().contains(query)) {
                hasil.add(p);
            }
        }
        if (hasil.isEmpty()) {
            throw new DataTidakDitemukanException(
                    "Tidak ditemukan partisipan dengan kata kunci '" + kataKunci.trim() + "'.");
        }
        return hasil;
    }

    public long hitungTotalDanaTerkumpul() {
        long total = 0;
        for (PartisipanAksi p : this.daftarPartisipan) {
            if (p instanceof DonasiMateri) {
                total += ((DonasiMateri) p).getJumlahDonasi();
            }
        }
        return total;
    }

    public int hitungTotalLogistikBarang() {
        int total = 0;
        for (PartisipanAksi p : this.daftarPartisipan) {
            if (p instanceof DonasiBarang) {
                total += ((DonasiBarang) p).getJumlahBarang();
            }
        }
        return total;
    }

    public int hitungJumlahRelawan() {
        int total = 0;
        for (PartisipanAksi p : this.daftarPartisipan) {
            if (p instanceof RelawanFisik) {
                total++;
            }
        }
        return total;
    }

    public void simpanDataKeFile(String path) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(new ArrayList<>(this.daftarPartisipan));
            oos.writeObject(new HashMap<>(this.daftarProgram));
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            List<PartisipanAksi> partisipanTerbaca = (List<PartisipanAksi>) ois.readObject();
            Map<String, ProgramAksi> programTerbaca = (Map<String, ProgramAksi>) ois.readObject();

            this.daftarPartisipan.clear();
            this.daftarPartisipan.addAll(partisipanTerbaca);

            this.daftarProgram.clear();
            this.daftarProgram.putAll(programTerbaca);

            PartisipanAksi.totalPartisipan = this.daftarPartisipan.size();
        }
    }

    public List<String> bacaLogKontribusiTeks(String pathLog) throws IOException {
        File file = new File(pathLog);
        List<String> baris = new ArrayList<>();
        if (!file.exists()) {
            return baris;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (!line.isBlank()) {
                    baris.add(line);
                }
            }
        }
        return baris;
    }
}