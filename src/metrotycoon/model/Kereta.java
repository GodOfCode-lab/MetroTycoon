package metrotycoon.model;

public abstract class Kereta {
    protected String id;
    protected String nama;
    protected int kapasitasPenumpang;
    protected double biayaOperasionalHarian;

    public Kereta(String id, String nama, int kapasitasPenumpang, double biayaOperasionalHarian) {
        this.id = id;
        this.nama = nama;
        this.kapasitasPenumpang = kapasitasPenumpang;
        this.biayaOperasionalHarian = biayaOperasionalHarian;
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

    public abstract String getJenis();

    public abstract int hitungWaktuTempuh(int waktuDasarMenit);

    public abstract double hitungTarif(double tarifDasar);

    @Override
    public String toString() {
        return String.format("[%s] %s (%s | Kapasitas: %d org | Ops: Rp%,.0f/hari)",
                id, nama, getJenis(), kapasitasPenumpang, biayaOperasionalHarian);
    }
}