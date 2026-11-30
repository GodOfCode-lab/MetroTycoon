package metrotycoon.model;

public class KeretaKomuter extends Kereta {
    public KeretaKomuter(String id, String nama) {
        super(id, nama, 150);
    }

    @Override
    public int hitungWaktuTempuh(int waktuDasar) {
        return waktuDasar;
    }

    @Override
    public double hitungTarif(double tarifDasar) {
        return tarifDasar;
    }

    @Override
    public String getJenis() {
        return "Komuter";
    }
}
