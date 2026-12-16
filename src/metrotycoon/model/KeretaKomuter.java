package metrotycoon.model;

public class KeretaKomuter extends Kereta {
    public KeretaKomuter(String id, String nama) {
        // Kapasitas besar (160 penumpang), 
        // biaya operasional hemat (Rp 800.000/hari)
        super(id, nama, 160
            , 800_000);
    }

    @Override
    public String getJenis() {
        return "Komuter";
    }

    @Override
    public int hitungWaktuTempuh(int waktuDasarMenit) {
        return waktuDasarMenit;
    }

    @Override
    public double hitungTarif(double tarifDasar) {
        return tarifDasar;
    }
}