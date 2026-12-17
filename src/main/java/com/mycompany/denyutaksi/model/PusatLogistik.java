package com.mycompany.denyutaksi.model;

import java.io.Serializable;

public class PusatLogistik implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String namaPosko;
    private final String alamatPosko;
    private final int kapasitasPaket;

    public PusatLogistik(String namaPosko, String alamatPosko, int kapasitasPaket) {
        this.namaPosko = namaPosko;
        this.alamatPosko = alamatPosko;
        this.kapasitasPaket = kapasitasPaket;
    }

    public String getNamaPosko() {
        return this.namaPosko;
    }

    public String getAlamatPosko() {
        return this.alamatPosko;
    }

    public int getKapasitasPaket() {
        return this.kapasitasPaket;
    }

    public String getInfoPosko() {
        return this.namaPosko + " (" + this.alamatPosko + ")";
    }
}