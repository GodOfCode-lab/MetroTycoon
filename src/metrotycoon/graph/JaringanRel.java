package metrotycoon.graph;

import java.util.*;
import metrotycoon.model.JalurRel;
import metrotycoon.model.Stasiun;

public class JaringanRel {
    private Map<String, Stasiun> daftarStasiun;
    private Map<Stasiun, Set<JalurRel>> adjacencyList;

    public JaringanRel() {
        this.daftarStasiun = new LinkedHashMap<>();
        this.adjacencyList = new HashMap<>();
    }

    public void tambahStasiun(Stasiun stasiun) {
        daftarStasiun.put(stasiun.getKode(), stasiun);
        adjacencyList.putIfAbsent(stasiun, new LinkedHashSet<>());
    }

    public Stasiun getStasiun(String kode) {
        if (kode == null) return null;
        return daftarStasiun.get(kode.toUpperCase());
    }

    public Collection<Stasiun> getSemuaStasiun() {
        return daftarStasiun.values();
    }

    public Set<JalurRel> getTetangga(Stasiun stasiun) {
        return adjacencyList.getOrDefault(stasiun, Collections.emptySet());
    }

    public JalurRel getRel(Stasiun asal, Stasiun tujuan) {
        for (JalurRel rel : getTetangga(asal)) {
            if (rel.getTujuan().equals(tujuan)) {
                return rel;
            }
        }
        return null;
    }

    public boolean adaRel(String kodeA, String kodeB) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null) return false;
        return getRel(a, b) != null;
    }

    public boolean sudahTerhubungAktif(String kodeA, String kodeB) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null) return false;
        JalurRel rel = getRel(a, b);
        return rel != null && rel.isAktif();
    }

    public boolean bangunRelDuaArah(String kodeA, String kodeB, int waktuMenit, double tarifDasar) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null || a.equals(b)) return false;
        if (adaRel(kodeA, kodeB)) return false;

        adjacencyList.get(a).add(new JalurRel(b, waktuMenit, tarifDasar, true));
        adjacencyList.get(b).add(new JalurRel(a, waktuMenit, tarifDasar, true));
        return true;
    }

    public boolean tambahRelNonAktifDuaArah(String kodeA, String kodeB, int waktuMenit, double tarifDasar) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null || a.equals(b)) return false;
        if (adaRel(kodeA, kodeB)) return false;

        adjacencyList.get(a).add(new JalurRel(b, waktuMenit, tarifDasar, false));
        adjacencyList.get(b).add(new JalurRel(a, waktuMenit, tarifDasar, false));
        return true;
    }

    public boolean aktifkanRelDuaArah(String kodeA, String kodeB) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null) return false;

        JalurRel relAB = getRel(a, b);
        JalurRel relBA = getRel(b, a);
        if (relAB == null || relBA == null || relAB.isAktif()) return false;

        relAB.setAktif(true);
        relBA.setAktif(true);
        return true;
    }

    public List<String> getDaftarRelNonAktif() {
        List<String> hasil = new ArrayList<>();
        Set<String> tercatat = new HashSet<>();
        for (Stasiun s : daftarStasiun.values()) {
            for (JalurRel rel : getTetangga(s)) {
                if (!rel.isAktif()) {
                    String k1 = s.getKode();
                    String k2 = rel.getTujuan().getKode();
                    String kunci = k1.compareTo(k2) < 0 ? k1 + "-" + k2 : k2 + "-" + k1;
                    if (!tercatat.contains(kunci)) {
                        tercatat.add(kunci);
                        hasil.add(String.format("%s (%s) <---> %s (%s) | Waktu: %d mnt | Tarif: Rp%,.0f",
                                k1, s.getNama(), k2, rel.getTujuan().getNama(),
                                rel.getWaktuMenit(), rel.getTarifDasar()));
                    }
                }
            }
        }
        return hasil;
    }

    public void tampilkanPetaVisual() {
        int relAktif = 0;
        int relNonAktif = 0;
        for (Stasiun s : daftarStasiun.values()) {
            for (JalurRel rel : getTetangga(s)) {
                if (rel.isAktif()) relAktif++;
                else relNonAktif++;
            }
        }

        String stPo = sudahTerhubungAktif("MN", "PO") ? "[PO:Ponorogo]" : "(PO:Nonaktif)";
        String stLm = sudahTerhubungAktif("KK", "LM") ? "[LM:Lumajang]" : "(LM:Nonaktif)";
        String stBo = sudahTerhubungAktif("KLT", "BO") ? "[BO:Bondowoso]" : "(BO:Nonaktif)";
        String jlrPo = sudahTerhubungAktif("MN", "PO") ? "===" : "...";
        String jlrLm = sudahTerhubungAktif("KK", "LM") ? "===" : "...";
        String jlrBo = sudahTerhubungAktif("KLT", "BO") ? "===" : "...";

        System.out.println("\n========================= PETA JARINGAN REL JAWA TIMUR =========================");
        System.out.printf("Statistik Graf: %d Stasiun | %d Rel Aktif | %d Rel Non-Aktif (Bisa Direaktivasi)%n",
                daftarStasiun.size(), relAktif / 2, relNonAktif / 2);
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("  [PANTURA]    [BJ:Bojonegoro] ===========> [SBI:Sby Pasarturi] === [SB:Sby Kota]");
        System.out.println("                                                    |                    |");
        System.out.println("  [BARAT]      [MN:Madiun] ===> [KTS:Kertosono] => [MR:Mojokerto] => [WO] => [SGU]");
        System.out.println("                  " + jlrPo + "               |                                  |");
        System.out.println("               " + stPo + "   [KD:Kediri] ===> [BL:Blitar] ==> [ML] ==> [SDA]");
        System.out.println("                                                                         |");
        System.out.println("  [TIMUR]      [BG:Bangil] ===> [PB:Probolinggo] ===> [KK:Klakah] ===> [JR:Jember]");
        System.out.println("                                                         " + jlrLm + "             |");
        System.out.println("                                                      " + stLm + "   [KLT:Kalisat]");
        System.out.println("                                                                      " + jlrBo + "      |");
        System.out.println("                                                                " + stBo + " [BWI] => [KTG]");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("[DAFTAR STASIUN & KONEKSI REL]");
        for (Stasiun s : daftarStasiun.values()) {
            System.out.printf("  %-24s (Peron: %d) -> ", s.toString(), s.getKapasitasPeron());
            Set<JalurRel> tetangga = getTetangga(s);
            if (tetangga.isEmpty()) {
                System.out.println("(Tidak ada rel)");
            } else {
                List<String> info = new ArrayList<>();
                for (JalurRel r : tetangga) {
                    String status = r.isAktif() ? "" : "[NONAKTIF]";
                    info.add(String.format("%s%s(%dm|Rp%.0fK)",
                            r.getTujuan().getKode(), status, r.getWaktuMenit(), r.getTarifDasar() / 1000.0));
                }
                System.out.println(String.join(", ", info));
            }
        }
        System.out.println("================================================================================");
    }
}