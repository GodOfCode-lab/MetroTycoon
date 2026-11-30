package metrotycoon.graph;

import java.util.*;
import metrotycoon.model.JalurRel;
import metrotycoon.model.Stasiun;

public class JaringanRel {
    private Map<Stasiun, Set<JalurRel>> adjList;
    private Map<String, Stasiun> indeksStasiun;

    public JaringanRel() {
        this.adjList = new HashMap<>();
        this.indeksStasiun = new LinkedHashMap<>();
    }

    public void tambahStasiun(Stasiun stasiun) {
        indeksStasiun.put(stasiun.getKode(), stasiun);
        adjList.putIfAbsent(stasiun, new HashSet<>());
    }

    public Stasiun getStasiun(String kode) {
        if (kode == null) return null;
        return indeksStasiun.get(kode.toUpperCase());
    }

    public Collection<Stasiun> getSemuaStasiun() {
        return indeksStasiun.values();
    }

    public boolean sudahTerhubung(Stasiun a, Stasiun b) {
        Set<JalurRel> tetangga = adjList.get(a);
        if (tetangga == null) return false;
        for (JalurRel rel : tetangga) {
            if (rel.getTujuan().equals(b)) return true;
        }
        return false;
    }

    public boolean bangunRelDuaArah(String kodeA, String kodeB, int waktuMenit, double tarifDasar) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null || a.equals(b) || sudahTerhubung(a, b)) {
            return false;
        }
        adjList.get(a).add(new JalurRel(b, waktuMenit, tarifDasar));
        adjList.get(b).add(new JalurRel(a, waktuMenit, tarifDasar));
        return true;
    }

    public Set<JalurRel> getTetangga(Stasiun s) {
        return adjList.getOrDefault(s, Collections.emptySet());
    }

    public JalurRel getRel(Stasiun asal, Stasiun tujuan) {
        for (JalurRel rel : getTetangga(asal)) {
            if (rel.getTujuan().equals(tujuan)) {
                return rel;
            }
        }
        return null;
    }

    public void tampilkanPeta() {
        System.out.println("\n--- PETA JARINGAN REL AKTIF ---");
        Set<String> tercetak = new HashSet<>();
        for (Stasiun asal : indeksStasiun.values()) {
            for (JalurRel rel : getTetangga(asal)) {
                String pasangan1 = asal.getKode() + "-" + rel.getTujuan().getKode();
                String pasangan2 = rel.getTujuan().getKode() + "-" + asal.getKode();
                if (!tercetak.contains(pasangan1) && !tercetak.contains(pasangan2)) {
                    System.out.printf("  %-18s <===( %2d mnt | Rp%,7.0f )===> %-18s%n",
                            asal.toString(), rel.getWaktuMenit(), rel.getTarifDasar(), rel.getTujuan().toString());
                    tercetak.add(pasangan1);
                }
            }
        }
    }
}
