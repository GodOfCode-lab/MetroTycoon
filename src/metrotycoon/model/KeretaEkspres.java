package metrotycoon.model;

public class KeretaEkspres extends Kereta {
    public KeretaEkspres(String id, String nama) {
        super(id, nama, 80);
    }

    @Override
    public int hitungWaktuTempuh(int waktuDasar) {
        // 30% lebih cepat dari waktu dasar
        return Math.max(1, (int) Math.round(waktuDasar * 0.7));
    }

    @Override
    public double hitungTarif(double tarifDasar) {
        // Tarif 1.5x lebih mahal
        return tarifDasar * 1.5;
    }

    @Override
    public String getJenis() {
        return "Ekspres";
    }
}
