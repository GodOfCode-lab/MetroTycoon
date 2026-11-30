package metrotycoon.model;

public class JadwalKereta {
    private Kereta kereta;
    private Stasiun asal;
    private Stasiun tujuan;
    private int waktuBerangkatMenit; // Disimpan dalam menit sejak 00:00 (misal 480 = 08:00)

    public JadwalKereta(Kereta kereta, Stasiun asal, Stasiun tujuan, int waktuBerangkatMenit) {
        this.kereta = kereta;
        this.asal = asal;
        this.tujuan = tujuan;
        this.waktuBerangkatMenit = waktuBerangkatMenit;
    }

    public Kereta getKereta() {
        return kereta;
    }

    public Stasiun getAsal() {
        return asal;
    }

    public Stasiun getTujuan() {
        return tujuan;
    }

    public int getWaktuBerangkatMenit() {
        return waktuBerangkatMenit;
    }

    public String getFormatJam() {
        int jam = (waktuBerangkatMenit / 60) % 24;
        int menit = waktuBerangkatMenit % 60;
        return String.format("%02d:%02d", jam, menit);
    }
}
