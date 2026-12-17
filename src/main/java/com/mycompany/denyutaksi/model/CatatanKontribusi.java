package com.mycompany.denyutaksi.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class CatatanKontribusi {
    public static final String DEFAULT_FILE_LOG = "log_aksi.txt";

    public static String prosesKontribusi(PartisipanAksi partisipan, ProgramAksi program) throws IOException {
        return catatKontribusi(partisipan, program, LocalDate.now(), DEFAULT_FILE_LOG);
    }

    public static String catatKontribusi(PartisipanAksi partisipan, ProgramAksi program,
                                         LocalDate tanggal, String pathLog) throws IOException {
        if (partisipan == null || program == null || tanggal == null) {
            throw new IllegalArgumentException("Partisipan, program, dan tanggal kontribusi wajib diisi.");
        }

        if (partisipan instanceof RelawanFisik) {
            program.tambahRelawanTerdaftar();
        } else if (partisipan instanceof DonasiMateri) {
            DonasiMateri donatur = (DonasiMateri) partisipan;
            program.tambahDanaTerkumpul(donatur.getJumlahDonasi());
        }

        StringBuilder struk = new StringBuilder();
        struk.append("Partisipan : ").append(partisipan.getNama())
                .append(String.format(" (#%03d)\n", partisipan.getId()));
        struk.append("Program    : ").append(program.getNamaProgram())
                .append(" [").append(program.getKodeProgram()).append("]\n");
        struk.append("Tanggal    : ").append(tanggal).append("\n");
        struk.append("Aktivitas  : ").append(partisipan.caraPartisipasi()).append("\n");

        if (partisipan instanceof VerifikasiData) {
            struk.append("Verifikasi : ").append(((VerifikasiData) partisipan).verifikasiBerkas()).append("\n");
        }

        try (FileWriter writer = new FileWriter(pathLog, true)) {
            String barisLog = String.format("[%s] #%03d %s -> %s (%s) | %s%n",
                    tanggal, partisipan.getId(), partisipan.getNama(),
                    program.getKodeProgram(), program.getNamaProgram(),
                    partisipan.caraPartisipasi());
            writer.write(barisLog);
        }

        return struk.toString();
    }
}