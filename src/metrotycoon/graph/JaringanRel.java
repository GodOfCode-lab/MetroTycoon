package metrotycoon.graph;

import java.util.*;
import metrotycoon.model.JalurRel;
import metrotycoon.model.Stasiun;

public class JaringanRel {
    private Map<Stasiun, Set<JalurRel>> adjList;
    private Map<String, Stasiun> indeksStasiun;

    // Ubah ke false jika terminal Windows lama menampilkan kode ANSI seperti [33m
    private static final boolean PAKAI_WARNA = true;

    private static final String ANSI_RESET  = "\u001B[0m";
    private static final String ANSI_KUNING = "\u001B[93;1m";       // Stasiun aktif reguler
    private static final String ANSI_ORANYE = "\u001B[38;5;208;1m"; // Stasiun aktif percabangan/hub
    private static final String ANSI_ABU    = "\u001B[90m";         // Stasiun & rel non-aktif
    private static final String ANSI_REL    = "\u001B[37m";         // Rel aktif
    private static final String ANSI_WAKTU  = "\u001B[96m";         // Angka waktu tempuh

    private static final Set<String> STASIUN_HUB = new HashSet<>(
            Arrays.asList("KTS", "WO", "BG", "KK", "KLT"));

    private static final String[][] PASANGAN_UTAMA = {
            {"BJ", "SBI"}, {"SBI", "SB"}, {"SB", "SGU"}, {"SGU", "WO"},
            {"WO", "MR"}, {"MR", "KTS"}, {"KTS", "MN"}, {"MN", "PO"},
            {"KTS", "KD"}, {"KD", "BL"}, {"BL", "ML"}, {"ML", "BG"},
            {"WO", "SDA"}, {"SDA", "BG"}, {"BG", "PB"}, {"PB", "KK"},
            {"KK", "LM"}, {"KK", "JR"}, {"JR", "KLT"}, {"KLT", "BO"},
            {"KLT", "BWI"}, {"BWI", "KTG"}
    };

    public JaringanRel() {
        this.adjList = new HashMap<>();
        this.indeksStasiun = new LinkedHashMap<>();
    }

    public void tambahStasiun(Stasiun stasiun) {
        if (stasiun == null || stasiun.getKode() == null) {
            return;
        }
        indeksStasiun.put(stasiun.getKode().trim().toUpperCase(), stasiun);
        adjList.putIfAbsent(stasiun, new HashSet<>());
    }

    public Stasiun getStasiun(String kode) {
        if (kode == null) {
            return null;
        }
        return indeksStasiun.get(kode.trim().toUpperCase());
    }

    public Collection<Stasiun> getSemuaStasiun() {
        return indeksStasiun.values();
    }

    public Set<JalurRel> getTetangga(Stasiun s) {
        if (s == null) {
            return Collections.emptySet();
        }
        return adjList.getOrDefault(s, Collections.emptySet());
    }

    public JalurRel getRel(Stasiun asal, Stasiun tujuan) {
        if (asal == null || tujuan == null) {
            return null;
        }
        for (JalurRel rel : getTetangga(asal)) {
            if (rel.getTujuan().equals(tujuan)) {
                return rel;
            }
        }
        return null;
    }

    // Cek apakah sudah ada rel (baik aktif maupun non-aktif)
    public boolean adaRel(Stasiun a, Stasiun b) {
        return getRel(a, b) != null;
    }

    // Overloading untuk argumen String dari MetroTycoonApp.java
    public boolean adaRel(String kodeA, String kodeB) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        return adaRel(a, b);
    }

    // Kompatibilitas dengan pemanggilan lama
    public boolean sudahTerhubung(Stasiun a, Stasiun b) {
        return adaRel(a, b);
    }

    // Cek apakah dua stasiun sudah terhubung oleh rel berstatus AKTIF
    public boolean sudahTerhubungAktif(Stasiun a, Stasiun b) {
        JalurRel rel = getRel(a, b);
        return rel != null && rel.isAktif();
    }

    // Overloading untuk argumen String dari MetroTycoonApp.java
    public boolean sudahTerhubungAktif(String kodeA, String kodeB) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        return sudahTerhubungAktif(a, b);
    }

    // Menambahkan segmen rel baru dua arah berstatus AKTIF
    public boolean bangunRelDuaArah(String kodeA, String kodeB, int waktuMenit, double tarifDasar) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null || a.equals(b) || waktuMenit <= 0 || tarifDasar <= 0 || adaRel(a, b)) {
            return false;
        }
        adjList.putIfAbsent(a, new HashSet<>());
        adjList.putIfAbsent(b, new HashSet<>());
        adjList.get(a).add(new JalurRel(b, waktuMenit, tarifDasar, true));
        adjList.get(b).add(new JalurRel(a, waktuMenit, tarifDasar, true));
        return true;
    }

    // Menambahkan segmen rel cabang dua arah berstatus NON-AKTIF (untuk fitur reaktivasi)
    public boolean tambahRelNonAktifDuaArah(String kodeA, String kodeB, int waktuMenit, double tarifDasar) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null || a.equals(b) || waktuMenit <= 0 || tarifDasar <= 0 || adaRel(a, b)) {
            return false;
        }
        adjList.putIfAbsent(a, new HashSet<>());
        adjList.putIfAbsent(b, new HashSet<>());
        adjList.get(a).add(new JalurRel(b, waktuMenit, tarifDasar, false));
        adjList.get(b).add(new JalurRel(a, waktuMenit, tarifDasar, false));
        return true;
    }

    // Mengaktifkan kembali jalur rel dua arah yang semula NON-AKTIF
    public boolean aktifkanRelDuaArah(String kodeA, String kodeB) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null) {
            return false;
        }
        JalurRel relAB = getRel(a, b);
        JalurRel relBA = getRel(b, a);
        if (relAB == null || relBA == null || (relAB.isAktif() && relBA.isAktif())) {
            return false;
        }
        relAB.setAktif(true);
        relBA.setAktif(true);
        return true;
    }

    // Mengambil daftar segmen rel NON-AKTIF tanpa duplikat dua arah (List<String>)
    public List<String> getDaftarRelNonAktif() {
        List<String> daftar = new ArrayList<>();
        Set<String> tercatat = new HashSet<>();

        for (Stasiun asal : indeksStasiun.values()) {
            for (JalurRel rel : getTetangga(asal)) {
                if (!rel.isAktif()) {
                    String kA = asal.getKode();
                    String kB = rel.getTujuan().getKode();
                    String key1 = kA + "-" + kB;
                    String key2 = kB + "-" + kA;

                    if (!tercatat.contains(key1) && !tercatat.contains(key2)) {
                        daftar.add(String.format("%s <-> %s (%d mnt | Rp%,.0f)",
                                kA, kB, rel.getWaktuMenit(), rel.getTarifDasar()));
                        tercatat.add(key1);
                    }
                }
            }
        }
        return daftar;
    }

    // Tampilan daftar segmen rel dalam format teks sederhana
    public void tampilkanPeta() {
        System.out.println("\n--- DAFTAR JARINGAN REL ---");
        Set<String> tercetak = new HashSet<>();
        for (Stasiun asal : indeksStasiun.values()) {
            for (JalurRel rel : getTetangga(asal)) {
                String kA = asal.getKode();
                String kB = rel.getTujuan().getKode();
                String pasangan1 = kA + "-" + kB;
                String pasangan2 = kB + "-" + kA;
                if (!tercetak.contains(pasangan1) && !tercetak.contains(pasangan2)) {
                    String status = rel.isAktif() ? "AKTIF" : "NON-AKTIF";
                    System.out.printf("  %-22s <===( %3d mnt | Rp%,7.0f | %-9s )===> %-22s%n",
                            asal.toString(), rel.getWaktuMenit(), rel.getTarifDasar(), status, rel.getTujuan().toString());
                    tercetak.add(pasangan1);
                }
            }
        }
    }

    // Tampilan peta visual ASCII Jawa Timur (22 stasiun, bobot & status rel dinamis)
    public void tampilkanPetaVisual() {
        int relAktif = 0;
        int relNonAktif = 0;
        Set<String> sudahDihitung = new HashSet<>();
        Set<String> setUtama = buatSetPasanganUtama();
        List<String> jalurTambahan = new ArrayList<>();

        for (Stasiun asal : indeksStasiun.values()) {
            for (JalurRel rel : getTetangga(asal)) {
                String k1 = asal.getKode();
                String k2 = rel.getTujuan().getKode();
                String p1 = k1 + "-" + k2;
                String p2 = k2 + "-" + k1;
                if (sudahDihitung.contains(p1) || sudahDihitung.contains(p2)) {
                    continue;
                }
                sudahDihitung.add(p1);

                if (rel.isAktif()) {
                    relAktif++;
                    if (!setUtama.contains(p1) && !setUtama.contains(p2)) {
                        jalurTambahan.add(String.format("  * %s <---( %d mnt | Rp%,.0f )---> %s",
                                k1, rel.getWaktuMenit(), rel.getTarifDasar(), k2));
                    }
                } else {
                    relNonAktif++;
                }
            }
        }

        final int LEBAR = 102;
        final int TINGGI = 19;
        char[][] grid = new char[TINGGI][LEBAR];
        String[][] warna = new String[TINGGI][LEBAR];
        for (int r = 0; r < TINGGI; r++) {
            Arrays.fill(grid[r], ' ');
            Arrays.fill(warna[r], "");
        }

        // --- Baris 0: BJ --- SBI --- SB ---
        putNode(grid, warna, 0, 24, "BJ");
        putEdgeH(grid, warna, 0, 28, 8, "BJ", "SBI");
        putNode(grid, warna, 0, 36, "SBI");
        putEdgeH(grid, warna, 0, 41, 6, "SBI", "SB");
        putNode(grid, warna, 0, 47, "SB");

        // --- SB -> SGU -> WO ---
        putEdgeDiag(grid, warna, 1, 48, "|", ":", "SB", "SGU", false);
        putEdgeDiag(grid, warna, 2, 48, "|", ":", "SB", "SGU", true);
        putNode(grid, warna, 3, 46, "SGU");

        putEdgeDiag(grid, warna, 4, 46, "/", ":", "SGU", "WO", true);
        putEdgeDiag(grid, warna, 5, 45, "/", ":", "SGU", "WO", false);

        // --- MR --- WO ---
        putNode(grid, warna, 6, 28, "MR");
        putEdgeH(grid, warna, 6, 32, 10, "WO", "MR");
        putNode(grid, warna, 6, 42, "WO");

        // --- KTS -> MR & WO -> SDA ---
        putEdgeDiag(grid, warna, 7, 27, "/", ":", "MR", "KTS", true);
        putEdgeDiag(grid, warna, 8, 26, "/", ":", "MR", "KTS", false);

        putEdgeDiag(grid, warna, 7, 45, "\\", ":", "WO", "SDA", false);
        putEdgeDiag(grid, warna, 8, 46, "\\", ":", "WO", "SDA", true);

        // --- Baris 9: MN --- KTS & SDA ---
        putNode(grid, warna, 9, 4, "MN");
        putEdgeH(grid, warna, 9, 8, 12, "KTS", "MN");
        putNode(grid, warna, 9, 20, "KTS");
        putNode(grid, warna, 9, 47, "SDA");

        // --- MN -> PO (cabang non-aktif), KTS -> KD, SDA -> BG ---
        putEdgeDiag(grid, warna, 10, 4, "/", ":", "MN", "PO", true);
        putEdgeDiag(grid, warna, 11, 3, "/", ":", "MN", "PO", false);
        putNode(grid, warna, 12, 0, "PO");

        putEdgeDiag(grid, warna, 10, 22, "|", ":", "KTS", "KD", false);
        putEdgeDiag(grid, warna, 11, 22, "|", ":", "KTS", "KD", true);
        putNode(grid, warna, 12, 20, "KD");

        putEdgeDiag(grid, warna, 10, 50, "\\", ":", "SDA", "BG", false);
        putEdgeDiag(grid, warna, 11, 51, "\\", ":", "SDA", "BG", true);

        // --- Baris 12: BG --- PB ---
        putNode(grid, warna, 12, 52, "BG");
        putEdgeH(grid, warna, 12, 56, 6, "BG", "PB");
        putNode(grid, warna, 12, 62, "PB");

        // --- KD -> BL, ML -> BG, PB -> KK ---
        putEdgeDiag(grid, warna, 13, 23, "\\", ":", "KD", "BL", false);
        putEdgeDiag(grid, warna, 14, 24, "\\", ":", "KD", "BL", true);

        putEdgeDiag(grid, warna, 13, 50, "/", ":", "ML", "BG", false);
        putEdgeDiag(grid, warna, 14, 49, "/", ":", "ML", "BG", true);

        putEdgeDiag(grid, warna, 13, 64, "\\", ":", "PB", "KK", false);
        putEdgeDiag(grid, warna, 14, 65, "\\", ":", "PB", "KK", true);

        // --- Baris 15: BL --- ML, KK, BO (non-aktif), KTG ---
        putNode(grid, warna, 15, 25, "BL");
        putEdgeH(grid, warna, 15, 29, 16, "BL", "ML");
        putNode(grid, warna, 15, 45, "ML");
        putNode(grid, warna, 15, 66, "KK");
        putNode(grid, warna, 15, 85, "BO");
        putNode(grid, warna, 15, 96, "KTG");

        // --- KK -> LM (non-aktif), KK -> JR, KLT -> BO (non-aktif), BWI -> KTG ---
        putEdgeDiag(grid, warna, 16, 65, "/", ":", "KK", "LM", false);
        putEdgeDiag(grid, warna, 17, 64, "/", ":", "KK", "LM", true);

        putEdgeDiag(grid, warna, 16, 69, "\\", ":", "KK", "JR", false);
        putEdgeDiag(grid, warna, 17, 70, "\\", ":", "KK", "JR", true);

        putEdgeDiag(grid, warna, 16, 84, "/", ":", "KLT", "BO", false);
        putEdgeDiag(grid, warna, 17, 83, "/", ":", "KLT", "BO", true);

        putEdgeDiag(grid, warna, 16, 95, "/", ":", "BWI", "KTG", false);
        putEdgeDiag(grid, warna, 17, 94, "/", ":", "BWI", "KTG", true);

        // --- Baris 18: LM, JR --- KLT --- BWI ---
        putNode(grid, warna, 18, 60, "LM");
        putNode(grid, warna, 18, 71, "JR");
        putEdgeH(grid, warna, 18, 75, 4, "JR", "KLT");
        putNode(grid, warna, 18, 79, "KLT");
        putEdgeH(grid, warna, 18, 84, 7, "KLT", "BWI");
        putNode(grid, warna, 18, 91, "BWI");

        String garisTebal = ulang("=", 101);
        String garisTipis = ulang("-", 101);
        System.out.println("\n" + garisTebal);
        System.out.println("                                PETA JARINGAN REL JAWA TIMUR");
        System.out.printf("Statistik Graf: %d Stasiun | %d Rel Aktif | %d Rel Non-Aktif%n",
                indeksStasiun.size(), relAktif, relNonAktif);
        System.out.println(garisTipis);

        for (int r = 0; r < TINGGI; r++) {
            cetakBarisKanvas(grid[r], warna[r]);
        }

        if (!jalurTambahan.isEmpty()) {
            System.out.println(garisTipis);
            System.out.println("Jalur Pintas / Tambahan Aktif:");
            for (String info : jalurTambahan) {
                System.out.println(info);
            }
        }

        System.out.println(garisTipis);
        System.out.println("Keterangan:");
        System.out.println("  * Angka pada garis   = Estimasi waktu tempuh antar kedua stasiun (menit)");
        System.out.println("  * --- / | / \\        = Jalur Rel Aktif");
        System.out.println("  * . / :              = Jalur Rel Non-Aktif (dapat direaktivasi)");
        System.out.println("  * " + bungkusWarna("[KODE]", ANSI_KUNING) + "             = Stasiun Aktif Reguler");
        System.out.println("  * " + bungkusWarna("<KODE>", ANSI_ORANYE) + "             = Stasiun Aktif Percabangan / Hub (KTS, WO, BG, KK, KLT)");
        System.out.println("  * " + bungkusWarna("(KODE)", ANSI_ABU)    + "             = Stasiun Non-Aktif (PO, LM, BO)");
        System.out.println(garisTebal);
    }

    private Set<String> buatSetPasanganUtama() {
        Set<String> set = new HashSet<>();
        for (String[] p : PASANGAN_UTAMA) {
            set.add(p[0] + "-" + p[1]);
        }
        return set;
    }

    private JalurRel ambilRel(String kodeA, String kodeB) {
        Stasiun a = getStasiun(kodeA);
        Stasiun b = getStasiun(kodeB);
        if (a == null || b == null) {
            return null;
        }
        return getRel(a, b);
    }

    private boolean isStasiunPunyaRelAktif(String kode) {
        Stasiun s = getStasiun(kode);
        if (s == null) {
            return false;
        }
        for (JalurRel rel : getTetangga(s)) {
            if (rel.isAktif()) {
                return true;
            }
        }
        return false;
    }

    private void putNode(char[][] grid, String[][] warna, int r, int c, String kode) {
        boolean aktif = isStasiunPunyaRelAktif(kode);
        boolean hub = STASIUN_HUB.contains(kode);
        if (!aktif) {
            putText(grid, warna, r, c, "(" + kode + ")", ANSI_ABU);
        } else if (hub) {
            putText(grid, warna, r, c, "<" + kode + ">", ANSI_ORANYE);
        } else {
            putText(grid, warna, r, c, "[" + kode + "]", ANSI_KUNING);
        }
    }

    private void putEdgeH(char[][] grid, String[][] warna, int r, int c, int span, String a, String b) {
        JalurRel rel = ambilRel(a, b);
        boolean aktif = (rel != null) && rel.isAktif();
        String ch = aktif ? "-" : ".";
        String wStr = (rel != null) ? String.valueOf(rel.getWaktuMenit()) : "";
        int pad = Math.max(0, span - wStr.length());
        int kiri = pad / 2;
        int kanan = pad - kiri;

        putText(grid, warna, r, c, ulang(ch, kiri), aktif ? ANSI_REL : ANSI_ABU);
        if (!wStr.isEmpty()) {
            putText(grid, warna, r, c + kiri, wStr, aktif ? ANSI_WAKTU : ANSI_ABU);
        }
        putText(grid, warna, r, c + kiri + wStr.length(), ulang(ch, kanan), aktif ? ANSI_REL : ANSI_ABU);
    }

    private void putEdgeDiag(char[][] grid, String[][] warna, int r, int c,
                             String simAktif, String simNonAktif,
                             String a, String b, boolean tampilWaktu) {
        JalurRel rel = ambilRel(a, b);
        boolean aktif = (rel != null) && rel.isAktif();
        putText(grid, warna, r, c, aktif ? simAktif : simNonAktif, aktif ? ANSI_REL : ANSI_ABU);
        if (tampilWaktu && rel != null) {
            putText(grid, warna, r, c + 2, String.valueOf(rel.getWaktuMenit()),
                    aktif ? ANSI_WAKTU : ANSI_ABU);
        }
    }

    private void putText(char[][] grid, String[][] warna, int r, int c, String teks, String kodeWarna) {
        for (int i = 0; i < teks.length(); i++) {
            int col = c + i;
            if (r >= 0 && r < grid.length && col >= 0 && col < grid[0].length) {
                grid[r][col] = teks.charAt(i);
                warna[r][col] = kodeWarna;
            }
        }
    }

    private void cetakBarisKanvas(char[] baris, String[] barisWarna) {
        int akhir = baris.length - 1;
        while (akhir >= 0 && baris[akhir] == ' ') {
            akhir--;
        }
        StringBuilder sb = new StringBuilder();
        String warnaAktif = "";
        for (int c = 0; c <= akhir; c++) {
            if (PAKAI_WARNA && !barisWarna[c].equals(warnaAktif)) {
                warnaAktif = barisWarna[c];
                sb.append(warnaAktif.isEmpty() ? ANSI_RESET : warnaAktif);
            }
            sb.append(baris[c]);
        }
        if (PAKAI_WARNA && !warnaAktif.isEmpty()) {
            sb.append(ANSI_RESET);
        }
        System.out.println(sb.toString());
    }

    private String bungkusWarna(String teks, String kodeWarna) {
        return PAKAI_WARNA ? (kodeWarna + teks + ANSI_RESET) : teks;
    }

    private String ulang(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(s);
        }
        return sb.toString();
    }
}