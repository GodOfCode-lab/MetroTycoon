package metrotycoon.model;

public abstract class Kereta {
    private String id;
    private String nama;
    private int kapasitasPenumpang;

    public Kereta(String id, String nama, int kapasitasPenumpang) {
        this.id = id.toUpperCase();
        this.nama = nama;
        this.kapasitasPenumpang = kapasitasPenumpang;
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

    public abstract int hitungWaktuTempuh(int waktuDasar);

    public abstract double hitungTarif(double tarifDasar);

    public abstract String getJenis();

    @Override
    public String toString() {
        return String.format("%s - %s [%s | Kap: %d]", id, nama, getJenis(), kapasitasPenumpang);
    }
}
