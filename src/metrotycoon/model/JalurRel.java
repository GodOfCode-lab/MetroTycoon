package metrotycoon.model;

import java.util.Objects;

public class JalurRel {
    private Stasiun tujuan;
    private int waktuMenit;
    private double tarifDasar;

    public JalurRel(Stasiun tujuan, int waktuMenit, double tarifDasar) {
        this.tujuan = tujuan;
        this.waktuMenit = waktuMenit;
        this.tarifDasar = tarifDasar;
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
        return String.format("-> %s (%d mnt | Rp%,.0f)", tujuan.getKode(), waktuMenit, tarifDasar);
    }
}
