package metrotycoon.model;

import java.util.Objects;

public class JalurRel {
    private Stasiun tujuan;
    private int waktuMenit;
    private double tarifDasar;
    private boolean aktif;

    public JalurRel(Stasiun tujuan, int waktuMenit, double tarifDasar) {
        this(tujuan, waktuMenit, tarifDasar, true);
    }

    public JalurRel(Stasiun tujuan, int waktuMenit, double tarifDasar, boolean aktif) {
        this.tujuan = tujuan;
        this.waktuMenit = waktuMenit;
        this.tarifDasar = tarifDasar;
        this.aktif = aktif;
    }

    public Stasiun getTujuan() {
        return tujuan;
    }

    public int getWaktuMenit() {
        return waktuMenit;
    }

    public double getTarifDasar() {
        return tarifDasar;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        JalurRel jalurRel = (JalurRel) o;
        return Objects.equals(tujuan, jalurRel.tujuan);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tujuan);
    }

    @Override
    public String toString() {
        String statusRel = aktif ? "AKTIF" : "NON-AKTIF";
        return String.format("-> %s [%s] (%d mnt | Rp%,.0f)",
                tujuan.getKode(), statusRel, waktuMenit, tarifDasar);
    }
}