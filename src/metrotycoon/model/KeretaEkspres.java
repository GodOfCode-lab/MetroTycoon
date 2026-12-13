package metrotycoon.model;

public class KeretaEkspres extends Kereta {
    public KeretaEkspres(String id, String nama) {
        // Kapasitas 100 penumpang, waktu tempuh 30% lebih cepat, tarif 1.6x, ops Rp 1.400.000/hari
        super(id, nama, 100, 1_400_000);
    }

    @Override
    public String getJenis() {
        return "Ekspres";
    }

    @Override
    public int hitungWaktuTempuh(int waktuDasarMenit) {
        return (int) Math.round(waktuDasarMenit * 0.70);
    }

    @Override
    public double hitungTarif(double tarifDasar) {
        return tarifDasar * 1.6;
    }
}