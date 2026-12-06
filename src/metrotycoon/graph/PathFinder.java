package metrotycoon.graph;

import java.util.*;
import metrotycoon.model.JalurRel;
import metrotycoon.model.Stasiun;

public class PathFinder {

    private static class SimpulJarak implements Comparable<SimpulJarak> {
        Stasiun stasiun;
        double jarak;

        SimpulJarak(Stasiun stasiun, double jarak) {
            this.stasiun = stasiun;
            this.jarak = jarak;
        }

        @Override
        public int compareTo(SimpulJarak o) {
            return Double.compare(this.jarak, o.jarak);
        }
    }

    // ALGORITMA 1: Dijkstra's Algorithm (Hanya menelusuri jalur rel yang AKTIF)
    public HasilRute cariRuteDijkstra(JaringanRel graf, Stasiun asal, Stasiun tujuan, boolean prioritasWaktu) {
        if (asal == null || tujuan == null) return null;

        Map<Stasiun, Double> dist = new HashMap<>();
        Map<Stasiun, Stasiun> prev = new HashMap<>();
        PriorityQueue<SimpulJarak> pq = new PriorityQueue<>();

        for (Stasiun s : graf.getSemuaStasiun()) {
            dist.put(s, Double.POSITIVE_INFINITY);
        }
        dist.put(asal, 0.0);
        pq.offer(new SimpulJarak(asal, 0.0));

        while (!pq.isEmpty()) {
            SimpulJarak saatIni = pq.poll();
            Stasiun u = saatIni.stasiun;

            if (saatIni.jarak > dist.get(u)) continue;
            if (u.equals(tujuan)) break;

            for (JalurRel rel : graf.getTetangga(u)) {
                if (!rel.isAktif()) continue; // Abaikan jalur rel non-aktif

                Stasiun v = rel.getTujuan();
                double bobot = prioritasWaktu ? rel.getWaktuMenit() : rel.getTarifDasar();
                double jarakBaru = dist.get(u) + bobot;

                if (jarakBaru < dist.get(v)) {
                    dist.put(v, jarakBaru);
                    prev.put(v, u);
                    pq.offer(new SimpulJarak(v, jarakBaru));
                }
            }
        }

        return bangunHasilRute(graf, prev, asal, tujuan);
    }

    // ALGORITMA 2: Breadth-First Search (Hanya menelusuri jalur rel yang AKTIF)
    public HasilRute cariRuteBFS(JaringanRel graf, Stasiun asal, Stasiun tujuan) {
        if (asal == null || tujuan == null) return null;

        Queue<Stasiun> queue = new LinkedList<>();
        Set<Stasiun> visited = new HashSet<>();
        Map<Stasiun, Stasiun> prev = new HashMap<>();

        queue.offer(asal);
        visited.add(asal);

        while (!queue.isEmpty()) {
            Stasiun u = queue.poll();
            if (u.equals(tujuan)) break;

            for (JalurRel rel : graf.getTetangga(u)) {
                if (!rel.isAktif()) continue; // Abaikan jalur rel non-aktif

                Stasiun v = rel.getTujuan();
                if (!visited.contains(v)) {
                    visited.add(v);
                    prev.put(v, u);
                    queue.offer(v);
                }
            }
        }

        return bangunHasilRute(graf, prev, asal, tujuan);
    }

    private HasilRute bangunHasilRute(JaringanRel graf, Map<Stasiun, Stasiun> prev, Stasiun asal, Stasiun tujuan) {
        if (!asal.equals(tujuan) && !prev.containsKey(tujuan)) {
            return null;
        }

        LinkedList<Stasiun> jalur = new LinkedList<>();
        Stasiun curr = tujuan;
        while (curr != null) {
            jalur.addFirst(curr);
            curr = prev.get(curr);
        }

        int totalWaktu = 0;
        double totalTarif = 0;
        for (int i = 0; i < jalur.size() - 1; i++) {
            JalurRel rel = graf.getRel(jalur.get(i), jalur.get(i + 1));
            if (rel != null && rel.isAktif()) {
                totalWaktu += rel.getWaktuMenit();
                totalTarif += rel.getTarifDasar();
            }
        }

        return new HasilRute(jalur, totalWaktu, totalTarif);
    }
}