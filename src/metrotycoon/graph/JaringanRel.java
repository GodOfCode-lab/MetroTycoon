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

    public Set<JalurRel> getTetangga(Stasiun s) {
        return adjList.getOrDefault(s, Collections.emptySet());
    }

    public JalurRel getRel(Stasiun asal, Stasiun tujuan) {
        if (asal == null || tujuan == null) return null;
        for (JalurRel rel : getTetangga(asal)) {
            if (rel.getTujuan().equals(tujuan)) {
                return rel;
            }
        }
        return null;
    }

    public boolean adaRel(Stasiun a, Stasiun b) {
        return getRel(a, b) != null;
    }

    public boolean sudahTerhubungAktif(Stasiun a, Stasiun b) {
        JalurRel rel = getRel(a, b);
        return rel != null && rel.isAktif();
    }

    public boolean punyaRelAktif(Stasiun s) {
        for (JalurRel rel : getTetangga(s)) {
            if (rel.isAktif()) return true;
        }
        return false;
    }

    public boolean bangunRelDuaArah(String kodeA, String kodeB, int waktuMenit, double tarifDasar) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null || a.equals(b) || adaRel(a, b)) {
            return false;
        }
        adjList.get(a).add(new JalurRel(b, waktuMenit, tarifDasar, true));
        adjList.get(b).add(new JalurRel(a, waktuMenit, tarifDasar, true));
        return true;
    }

    public boolean tambahRelNonAktifDuaArah(String kodeA, String kodeB, int waktuMenit, double tarifDasar) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null || a.equals(b) || adaRel(a, b)) {
            return false;
        }
        adjList.get(a).add(new JalurRel(b, waktuMenit, tarifDasar, false));
        adjList.get(b).add(new JalurRel(a, waktuMenit, tarifDasar, false));
        return true;
    }

    public boolean aktifkanRelDuaArah(String kodeA, String kodeB) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null || a.equals(b)) return false;

        JalurRel relAB = getRel(a, b);
        JalurRel relBA = getRel(b, a);
        if (relAB == null || relBA == null || relAB.isAktif()) {
            return false;
        }
        relAB.setAktif(true);
        relBA.setAktif(true);
        return true;
    }

    public boolean adaJalurNonAktif() {
        for (Stasiun s : indeksStasiun.values()) {
            for (JalurRel rel : getTetangga(s)) {
                if (!rel.isAktif()) return true;
            }
        }
        return false;
    }

    public void tampilkanDaftarRelNonAktif() {
        System.out.println("\n--- DAFTAR JALUR REL NON-AKTIF (SIAP REAKTIVASI) ---");
        Set<String> tercetak = new HashSet<>();
        boolean ditemukan = false;

        for (Stasiun asal : indeksStasiun.values()) {
            for (JalurRel rel : getTetangga(asal)) {
                if (!rel.isAktif()) {
                    String pasangan1 = asal.getKode() + "-" + rel.getTujuan().getKode();
                    String pasangan2 = rel.getTujuan().getKode() + "-" + asal.getKode();
                    if (!tercetak.contains(pasangan1) && !tercetak.contains(pasangan2)) {
                        System.out.printf("  %-24s <=x=( NON-AKTIF | %3d mnt | Rp%,7.0f )=x=> %-24s%n",
                                asal.toString(), rel.getWaktuMenit(), rel.getTarifDasar(), rel.getTujuan().toString());
                        tercetak.add(pasangan1);
                        ditemukan = true;
                    }
                }
            }
        }

        if (!ditemukan) {
            System.out.println("  (Semua jalur rel non-aktif sudah diaktifkan kembali)");
        }
    }

    public void tampilkanPeta() {
        System.out.println("\n--- DAFTAR SEGMEN JALUR REL AKTIF (JAWA TIMUR) ---");
        Set<String> tercetak = new HashSet<>();
        for (Stasiun asal : indeksStasiun.values()) {
            for (JalurRel rel : getTetangga(asal)) {
                if (rel.isAktif()) {
                    String pasangan1 = asal.getKode() + "-" + rel.getTujuan().getKode();
                    String pasangan2 = rel.getTujuan().getKode() + "-" + asal.getKode();
                    if (!tercetak.contains(pasangan1) && !tercetak.contains(pasangan2)) {
                        System.out.printf("  %-24s <===( %3d mnt | Rp%,7.0f )===> %-24s%n",
                                asal.toString(), rel.getWaktuMenit(), rel.getTarifDasar(), rel.getTujuan().toString());
                        tercetak.add(pasangan1);
                    }
                }
            }
        }
        tampilkanDaftarRelNonAktif();
    }

    public void tampilkanPetaVisual() {
        int relAktif = 0;
        int relNonAktif = 0;

        for (Stasiun s : indeksStasiun.values()) {
            for (JalurRel rel : getTetangga(s)) {
                if (rel.isAktif()) relAktif++;
                else relNonAktif++;
            }
        }
        relAktif /= 2;
        relNonAktif /= 2;

        String jlrPonorogo  = sudahTerhubungAktif(getStasiun("MN"), getStasiun("PO"))  ? "||"   : "xx";
        String jlrLumajang  = sudahTerhubungAktif(getStasiun("KK"), getStasiun("LM"))  ? "||"   : "xx";
        String jlrBondowoso = sudahTerhubungAktif(getStasiun("KLT"), getStasiun("BO")) ? "||"   : "xx";
        String jlrSelatan   = sudahTerhubungAktif(getStasiun("BL"), getStasiun("ML"))  ? "====" : ". ..";
        String jlrTarik     = sudahTerhubungAktif(getStasiun("MR"), getStasiun("SDA")) ? "||"   : "..";
        String jlrKtgBo     = sudahTerhubungAktif(getStasiun("KTG"), getStasiun("BO")) ? "=== (Aktif)" : "(Belum dibangun)";

        System.out.println("\n=========================== PETA GRAF JARINGAN REL JAWA TIMUR ===========================");
        System.out.printf("Statistik Graf: %d Stasiun (|V|=%d) | Rel Aktif: %d | Rel Non-Aktif: %d%n%n",
                indeksStasiun.size(), indeksStasiun.size(), relAktif, relNonAktif);

        System.out.println("[KORIDOR UTARA - DAOP 8]");
        System.out.println("  [BJ: Bojonegoro] ==========> [SBI: Sby Pasarturi] ===> [SB: Sby Kota]");
        System.out.println("                                                               ||");
        System.out.println("[KORIDOR BARAT & TENGAH - DAOP 7 & 8]                    [SGU: Sby Gubeng]");
        System.out.println("  [MN: Madiun] ===> [KTS: Kertosono] ===> [MR: Mojokerto] ===> [WO: Wonokromo]");
        System.out.println("       " + jlrPonorogo + "                 |                      " + jlrTarik + "                   |");
        System.out.println("  [PO: Ponorogo]   [KD: Kediri]                 " + jlrTarik + "             [SDA: Sidoarjo]");
        System.out.println("                         |                      " + jlrTarik + "                   |");
        System.out.println("[JALUR KANTONG]    [BL: Blitar] " + jlrSelatan + "> [ML: Malang] <====== [BG: Bangil]");
        System.out.println("                                                                     |");
        System.out.println("[KORIDOR TIMUR / TAPAL KUDA - DAOP 9]                                v");
        System.out.println("  [PB: Probolinggo] ==> [KK: Klakah] ==> [JR: Jember] ==> [KLT: Kalisat] ==> [BWI] ==> [KTG]");
        System.out.println("                             " + jlrLumajang + "                                  " + jlrBondowoso);
        System.out.println("                        [LM: Lumajang]                     [BO: Bondowoso] " + jlrKtgBo);

        System.out.println("\n  Keterangan: (=== / ||) Rel Aktif | (xx) Rel Non-Aktif | (. .. / ..) Belum Dibangun");
        System.out.println("=========================================================================================");
    }
}