package metrotycoon.model;

import java.util.LinkedList;
import java.util.Objects;
import java.util.Queue;

public class Stasiun {
    private String kode;
    private String nama;
    private int kapasitasPeron;
    private Queue<Kereta> antreanPeron;

    public Stasiun(String kode, String nama, int kapasitasPeron) {
        this.kode = kode.toUpperCase();
        this.nama = nama;
        this.kapasitasPeron = kapasitasPeron;
        this.antreanPeron = new LinkedList<>();
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public int getKapasitasPeron() {
        return kapasitasPeron;
    }

    public Queue<Kereta> getAntreanPeron() {
        return antreanPeron;
    }

    public void masukAntrean(Kereta kereta) {
        antreanPeron.offer(kereta);
    }

    public Kereta berangkatkanDariPeron() {
        return antreanPeron.poll();
    }

    public void tambahPeron() {
        this.kapasitasPeron++;
    }

    public void resetPeronHarian() {
        this.antreanPeron.clear();
    }

    @Override
    public String toString() {
        return "[" + kode + "] " + nama;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Stasiun stasiun = (Stasiun) o;
        return Objects.equals(kode, stasiun.kode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kode);
    }
}