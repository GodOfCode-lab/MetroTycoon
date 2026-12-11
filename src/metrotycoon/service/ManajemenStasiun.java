package metrotycoon.service;

import java.util.ArrayList;
import java.util.List;
import metrotycoon.model.JadwalKereta;
import metrotycoon.model.Kereta;
import metrotycoon.model.Stasiun;

public class ManajemenStasiun {
    private List<JadwalKereta> papanJadwal;

    public ManajemenStasiun() {
        this.papanJadwal = new ArrayList<>();
    }

    public List<JadwalKereta> getPapanJadwal() {
        return papanJadwal;
    }

    public void tambahJadwal(JadwalKereta jadwal) {
        papanJadwal.add(jadwal);
        urutkanJadwalInsertionSort();
    }

    // ALGORITMA 3: Insertion Sort untuk mengurutkan jadwal kereta berdasarkan waktu berangkat
    public void urutkanJadwalInsertionSort() {
        for (int i = 1; i < papanJadwal.size(); i++) {
            JadwalKereta key = papanJadwal.get(i);
            int j = i - 1;

            while (j >= 0 && papanJadwal.get(j).getWaktuBerangkatMenit() > key.getWaktuBerangkatMenit()) {
                papanJadwal.set(j + 1, papanJadwal.get(j));
                j--;
            }
            papanJadwal.set(j + 1, key);
        }
    }

    public void tampilkanPapanJadwal() {
        System.out.println("\n=== PAPAN JADWAL KEBERANGKATAN (TERURUT - INSERTION SORT) ===");
        if (papanJadwal.isEmpty()) {
            System.out.println("  Belum ada jadwal kereta terdaftar.");
            return;
        }
        System.out.printf("  %-7s | %-8s | %-28s | %-8s -> %-8s%n",
                "JAM", "ID KA", "ARMADA", "ASAL", "TUJUAN");
        System.out.println("  ----------------------------------------------------------------------------");
        for (JadwalKereta j : papanJadwal) {
            System.out.printf("  %-7s | %-8s | %-28s | %-8s -> %-8s%n",
                    j.getFormatJam(),
                    j.getKereta().getId(),
                    j.getKereta().getNama() + " (" + j.getKereta().getJenis() + ")",
                    j.getAsal().getKode(),
                    j.getTujuan().getKode());
        }
    }

    // STRUKTUR DATA QUEUE (FIFO): Simulasi antrean peron stasiun
    public boolean prosesAntreanPeron(Stasiun stasiun, Kereta keretaBaru) {
        stasiun.masukAntrean(keretaBaru);
        if (stasiun.getAntreanPeron().size() > stasiun.getKapasitasPeron()) {
            Kereta berangkat = stasiun.berangkatkanDariPeron();
            System.out.printf("  [!] Peron %s PENUH (%d/%d) -> %s diberangkatkan (FIFO), %s menunggu.%n",
                    stasiun.getKode(), stasiun.getAntreanPeron().size(), stasiun.getKapasitasPeron(),
                    berangkat.getId(), keretaBaru.getId());
            return true;
        } else {
            System.out.printf("  [Peron %s] %s masuk peron (Terisi: %d/%d).%n",
                    stasiun.getKode(), keretaBaru.getId(),
                    stasiun.getAntreanPeron().size(), stasiun.getKapasitasPeron());
            return false;
        }
    }
}