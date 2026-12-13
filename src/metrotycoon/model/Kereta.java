package metrotycoon.model;

import java.util.List;
import java.util.stream.Collectors;

public abstract class Kereta {
    protected String id;
    protected String nama;
    protected int kapasitasPenumpang;
    protected double biayaOperasionalHarian;

    protected List<Stasiun> ruteTetap;
    protected int waktuTempuhRuteDasar;
    protected double tarifRuteDasar;
    protected String metodePemilihanRute;

    public Kereta(String id, String nama, int kapasitasPenumpang, double biayaOperasionalHarian) {
        this.id = id;
        this.nama = nama;
        this.kapasitasPenumpang = kapasitasPenumpang;
        this.biayaOperasionalHarian = biayaOperasionalHarian;
        this.ruteTetap = null;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public int getKapasitasPenumpang() {
        return kapasitasPenumpang;
    }

    public double getBiayaOperasionalHarian() {
        return biayaOperasionalHarian;
    }

    public boolean punyaRute() {
        return ruteTetap != null && ruteTetap.size() >= 2;
    }

    public void setRuteTetap(List<Stasiun> rute, int waktuDasar, double tarifDasar, String metode) {
        this.ruteTetap = rute;
        this.waktuTempuhRuteDasar = waktuDasar;
        this.tarifRuteDasar = tarifDasar;
        this.metodePemilihanRute = metode;
    }

    public List<Stasiun> getRuteTetap() { return ruteTetap; }
    public int getWaktuTempuhRuteDasar() { return waktuTempuhRuteDasar; }
    public double getTarifRuteDasar() { return tarifRuteDasar; }
    public String getMetodePemilihanRute() { return metodePemilihanRute; }

    // Mengecek apakah rute kereta ini (pulang-pergi) melayani segmen asal -> tujuan
    public boolean melayaniSegmen(Stasiun asal, Stasiun tujuan) {
        if (!punyaRute()) return false;
        return ruteTetap.contains(asal) && ruteTetap.contains(tujuan);
    }

    public String getRingkasanRute() {
        if (!punyaRute()) {
            return "BELUM DIATUR (Idle di Dipo)";
        }
        String jalurStr = ruteTetap.stream().map(Stasiun::getKode).collect(Collectors.joining(" <-> "));
        return String.format("%s [%s | %d mnt | Tiket Rp%,.0f]",
                jalurStr, metodePemilihanRute,
                hitungWaktuTempuh(waktuTempuhRuteDasar),
                hitungTarif(tarifRuteDasar));
    }

    public abstract String getJenis();

    public abstract int hitungWaktuTempuh(int waktuDasarMenit);

    public abstract double hitungTarif(double tarifDasar);

    @Override
    public String toString() {
        return String.format("[%s] %s (%s | Kapasitas: %d org | Ops: Rp%,.0f/hari)",
                id, nama, getJenis(), kapasitasPenumpang, biayaOperasionalHarian);
    }
}