package metrotycoon.app;

import java.util.*;
import metrotycoon.graph.HasilRute;
import metrotycoon.graph.JaringanRel;
import metrotycoon.graph.PathFinder;
import metrotycoon.model.*;
import metrotycoon.service.ManajemenStasiun;

public class MetroTycoonApp {
    // Kode warna ANSI untuk terminal VS Code
    private static final String RESET = "\u001B[0m";
    private static final String HIJAU = "\u001B[32m";
    private static final String KUNING = "\u001B[33m";
    private static final String MERAH = "\u001B[31m";
    private static final String BIRU = "\u001B[36m";
    private static final String UNGU = "\u001B[35m";

    // Konstanta Harga Infrastruktur & Armada (Disesuaikan dengan Target 100 Jt - 200 Jt)
    private static final double BIAYA_REAKTIVASI_REL = 2_000_000;
    private static final double BIAYA_BANGUN_REL_BARU = 3_500_000;
    private static final double HARGA_KERETA_KOMUTER = 3_000_000;
    private static final double HARGA_KERETA_EKSPRES = 5_000_000;
    private static final double BIAYA_TAMBAH_PERON = 1_500_000;

    private JaringanRel jaringanRel;
    private PathFinder pathFinder;
    private ManajemenStasiun manajemenStasiun;
    private List<Kereta> armadaKereta;
    private Random random;

    // Variabel State Permainan & Tingkat Kesulitan
    private String tingkatKesulitan = "MEDIUM";
    private boolean isSandbox = false;
    private int hari = 1;
    private final int maxHari = 10;
    private double modal;
    private double targetModal;
    private int reputasi = 85;
    private int targetReputasi;
    private int batasReputasiKalah;

    private enum PreferensiRute {
        TERCEPAT,     // Dijkstra (bobot waktuMenit)
        TERMURAH,     // Dijkstra (bobot tarifDasar)
        MIN_TRANSIT   // BFS (jumlah segmen/transit paling sedikit)
    }

    private static class PermintaanPenumpang {
        Stasiun asal;
        Stasiun tujuan;
        int jumlahPenumpang;
        PreferensiRute preferensi;

        PermintaanPenumpang(Stasiun asal, Stasiun tujuan, int jumlahPenumpang, PreferensiRute preferensi) {
            this.asal = asal;
            this.tujuan = tujuan;
            this.jumlahPenumpang = jumlahPenumpang;
            this.preferensi = preferensi;
        }
    }

    public MetroTycoonApp() {
        jaringanRel = new JaringanRel();
        pathFinder = new PathFinder();
        manajemenStasiun = new ManajemenStasiun();
        armadaKereta = new ArrayList<>();
        random = new Random();
        inisialisasiDuniaJawaTimur();
    }

    private void inisialisasiDuniaJawaTimur() {
        // 1. Daftarkan 22 Stasiun Jawa Timur (19 Stasiun Aktif + 3 Stasiun Jalur Non-Aktif)
        Stasiun[] stasiunList = {
            new Stasiun("MN",  "Madiun", 2),
            new Stasiun("KTS", "Kertosono", 2),
            new Stasiun("KD",  "Kediri", 1),
            new Stasiun("BL",  "Blitar", 1),
            new Stasiun("ML",  "Malang", 2),
            new Stasiun("MR",  "Mojokerto", 2),
            new Stasiun("WO",  "Wonokromo", 2),
            new Stasiun("SGU", "Surabaya Gubeng", 3),
            new Stasiun("SB",  "Surabaya Kota", 2),
            new Stasiun("SBI", "Surabaya Pasarturi", 3),
            new Stasiun("BJ",  "Bojonegoro", 1),
            new Stasiun("SDA", "Sidoarjo", 2),
            new Stasiun("BG",  "Bangil", 2),
            new Stasiun("PB",  "Probolinggo", 1),
            new Stasiun("KK",  "Klakah", 1),
            new Stasiun("JR",  "Jember", 2),
            new Stasiun("KLT", "Kalisat", 1),
            new Stasiun("BWI", "Banyuwangi Kota", 1),
            new Stasiun("KTG", "Ketapang", 2),
            // 3 Stasiun dengan Jalur Non-Aktif
            new Stasiun("PO",  "Ponorogo", 1),
            new Stasiun("LM",  "Lumajang", 1),
            new Stasiun("BO",  "Bondowoso", 1)
        };

        for (Stasiun s : stasiunList) {
            jaringanRel.tambahStasiun(s);
        }

        // 2. Bangun Jalur Rel Utama Aktif (Tarif dasar Rp15.000 - Rp45.000 per segmen)
        jaringanRel.bangunRelDuaArah("MN",  "KTS", 62, 35_000);
        jaringanRel.bangunRelDuaArah("KTS", "KD",  30, 20_000);
        jaringanRel.bangunRelDuaArah("KD",  "BL",  42, 25_000);
        jaringanRel.bangunRelDuaArah("BL",  "ML",  76, 40_000);
        jaringanRel.bangunRelDuaArah("ML",  "BG",  59, 30_000);

        jaringanRel.bangunRelDuaArah("KTS", "MR",  37, 25_000);
        jaringanRel.bangunRelDuaArah("MR",  "WO",  40, 25_000);
        jaringanRel.bangunRelDuaArah("WO",  "SGU", 10, 15_000);
        jaringanRel.bangunRelDuaArah("SGU", "SB",  12, 15_000);
        jaringanRel.bangunRelDuaArah("SB",  "SBI", 10, 15_000);
        jaringanRel.bangunRelDuaArah("SBI", "BJ",  95, 45_000);

        jaringanRel.bangunRelDuaArah("WO",  "SDA", 22, 20_000);
        jaringanRel.bangunRelDuaArah("SDA", "BG",  28, 20_000);
        jaringanRel.bangunRelDuaArah("BG",  "PB",  55, 30_000);
        jaringanRel.bangunRelDuaArah("PB",  "KK",  40, 25_000);
        jaringanRel.bangunRelDuaArah("KK",  "JR",  65, 35_000);
        jaringanRel.bangunRelDuaArah("JR",  "KLT", 25, 20_000);
        jaringanRel.bangunRelDuaArah("KLT", "BWI", 85, 45_000);
        jaringanRel.bangunRelDuaArah("BWI", "KTG", 18, 15_000);

        // 3. Tambahkan 3 Jalur Rel NON-AKTIF (Dapat direaktivasi pemain di Menu 3)
        jaringanRel.tambahRelNonAktifDuaArah("MN",  "PO", 35, 25_000);
        jaringanRel.tambahRelNonAktifDuaArah("KK",  "LM", 25, 20_000);
        jaringanRel.tambahRelNonAktifDuaArah("KLT", "BO", 30, 25_000);

        // 4. Inisialisasi Armada Awal (1 Komuter & 1 Ekspres)
        Kereta ka1 = new KeretaKomuter("KA-01", "Dhoho Penataran");
        Kereta ka2 = new KeretaEkspres("KA-02", "Logawa Ekspres");
        armadaKereta.add(ka1);
        armadaKereta.add(ka2);

        // 5. Jadwal Keberangkatan Awal (Otomatis terurut via Insertion Sort)
        manajemenStasiun.tambahJadwal(new JadwalKereta(ka2, jaringanRel.getStasiun("MN"), jaringanRel.getStasiun("JR"), 480)); // 08:00
        manajemenStasiun.tambahJadwal(new JadwalKereta(ka1, jaringanRel.getStasiun("SGU"), jaringanRel.getStasiun("BL"), 390)); // 06:30
    }

    private void pilihTingkatKesulitan(Scanner sc) {
        System.out.println(BIRU + "================================================================================" + RESET);
        System.out.println(BIRU + "              METRO TYCOON: SIMULASI PERKERETAAPIAN JAWA TIMUR                  " + RESET);
        System.out.println(BIRU + "================================================================================" + RESET);
        System.out.println("Pilih Tingkat Kesulitan Permainan:");
        System.out.println("  1. EASY    | Modal: Rp 10.000.000 | Target: Rp 100.000.000 | Reputasi >= 80%");
        System.out.println("  2. MEDIUM  | Modal: Rp  7.500.000 | Target: Rp 150.000.000 | Reputasi >= 90%");
        System.out.println("  3. HARD    | Modal: Rp  5.000.000 | Target: Rp 200.000.000 | Reputasi >= 95%");
        System.out.println("  4. SANDBOX | Modal: UNLIMITED     | Bebas Uji Algoritma (Dijkstra, BFS, Sort)");
        System.out.print("Masukkan pilihan (1-4): ");

        int pilihan = bacaAngka(sc);
        switch (pilihan) {
            case 1:
                tingkatKesulitan = "EASY";
                modal = 10_000_000;
                targetModal = 100_000_000;
                targetReputasi = 80;
                batasReputasiKalah = 40;
                reputasi = 85;
                break;
            case 3:
                tingkatKesulitan = "HARD";
                modal = 5_000_000;
                targetModal = 200_000_000;
                targetReputasi = 95;
                batasReputasiKalah = 60;
                reputasi = 85;
                break;
            case 4:
                tingkatKesulitan = "SANDBOX";
                isSandbox = true;
                modal = Double.POSITIVE_INFINITY;
                targetModal = 0;
                targetReputasi = 0;
                batasReputasiKalah = -1;
                reputasi = 100;
                break;
            case 2:
            default:
                tingkatKesulitan = "MEDIUM";
                modal = 7_500_000;
                targetModal = 150_000_000;
                targetReputasi = 90;
                batasReputasiKalah = 50;
                reputasi = 85;
                break;
        }

        System.out.println(HIJAU + "\nMode dipilih: [" + tingkatKesulitan + "]" + RESET);
        if (!isSandbox) {
            System.out.printf("Misi Anda: Capai saldo minimal Rp%,.0f dan Reputasi >= %d%% dalam %d hari!%n",
                    targetModal, targetReputasi, maxHari);
        } else {
            System.out.println("Mode Sandbox Aktif: Modal tidak terbatas & tidak ada kondisi Game Over.");
        }
    }

    private List<PermintaanPenumpang> bangkitkanPermintaanHarian() {
        List<Stasiun> stasiunTerhubung = new ArrayList<>();
        for (Stasiun s : jaringanRel.getSemuaStasiun()) {
            boolean punyaRelAktif = false;
            for (JalurRel r : jaringanRel.getTetangga(s)) {
                if (r.isAktif()) {
                    punyaRelAktif = true;
                    break;
                }
            }
            if (punyaRelAktif) stasiunTerhubung.add(s);
        }

        List<PermintaanPenumpang> daftar = new ArrayList<>();
        PreferensiRute[] semuaPref = PreferensiRute.values();

        // 3 Gelombang Penumpang per hari (80 - 160 penumpang per gelombang)
        for (int i = 0; i < 3; i++) {
            Stasiun asal = stasiunTerhubung.get(random.nextInt(stasiunTerhubung.size()));
            Stasiun tujuan;
            do {
                tujuan = stasiunTerhubung.get(random.nextInt(stasiunTerhubung.size()));
            } while (tujuan.equals(asal));

            int penumpang = 80 + random.nextInt(81); // 80 - 160 penumpang
            PreferensiRute pref = semuaPref[i % semuaPref.length];
            daftar.add(new PermintaanPenumpang(asal, tujuan, penumpang, pref));
        }
        return daftar;
    }

    public void jalankanGame() {
        Scanner sc = new Scanner(System.in);
        pilihTingkatKesulitan(sc);

        while (hari <= maxHari && (isSandbox || (modal > 0 && reputasi >= batasReputasiKalah))) {
            List<PermintaanPenumpang> permintaanHariIni = bangkitkanPermintaanHarian();
            boolean hariSelesai = false;

            while (!hariSelesai) {
                tampilkanDashboard(permintaanHariIni);
                System.out.println("\n[MENU AKSI DIREKTUR OPERASIONAL]");
                System.out.println("1. Lihat Peta Jaringan Rel Jawa Timur");
                System.out.println("2. Uji Perbandingan Rute (Dijkstra Tercepat/Termurah vs BFS Minim Transit)");
                System.out.printf("3. Reaktivasi Jalur Rel Non-Aktif (Biaya: Rp%,.0f)%n", BIAYA_REAKTIVASI_REL);
                System.out.printf("4. Bangun Jalur Rel Pintas Baru Bebas Antar-Stasiun (Biaya: Rp%,.0f)%n", BIAYA_BANGUN_REL_BARU);
                System.out.printf("5. Beli Armada Kereta Baru (Komuter Rp%,.0f | Ekspres Rp%,.0f)%n",
                        HARGA_KERETA_KOMUTER, HARGA_KERETA_EKSPRES);
                System.out.printf("6. Tambah Kapasitas Peron Stasiun (Biaya: Rp%,.0f)%n", BIAYA_TAMBAH_PERON);
                System.out.println("7. Kelola & Urutkan Papan Jadwal (Insertion Sort)");
                System.out.println("8. Jalankan Operasional & Akhiri Hari Ini ->");
                System.out.println("0. Keluar Permainan");
                System.out.print("Pilih menu (0-8): ");

                int pilihan = bacaAngka(sc);
                switch (pilihan) {
                    case 1:
                        jaringanRel.tampilkanPetaVisual();
                        break;
                    case 2:
                        menuCekRute(sc);
                        break;
                    case 3:
                        menuReaktivasiRel(sc);
                        break;
                    case 4:
                        menuBangunRelBebas(sc);
                        break;
                    case 5:
                        menuBeliKereta(sc);
                        break;
                    case 6:
                        menuTambahPeron(sc);
                        break;
                    case 7:
                        menuJadwal(sc);
                        break;
                    case 8:
                        eksekusiAkhirHari(permintaanHariIni);
                        hariSelesai = true;
                        hari++;
                        break;
                    case 0:
                        System.out.println("Permainan dihentikan. Terima kasih telah bermain MetroTycoon!");
                        sc.close();
                        return;
                    default:
                        System.out.println(MERAH + "Pilihan menu tidak valid!" + RESET);
                }
            }
        }

        tampilkanHasilAkhir();
        sc.close();
    }

    private void tampilkanDashboard(List<PermintaanPenumpang> permintaan) {
        String infoModal = isSandbox ? "UNLIMITED (Sandbox)" : String.format("Rp%,.0f", modal);
        String infoTarget = isSandbox ? "Bebas Uji Algoritma"
                : String.format("Target: Rp%,.0f | Rep >= %d%%", targetModal, targetReputasi);

        System.out.println("\n================================================================================");
        System.out.printf("  [%s] HARI KE-%d/%d | MODAL: %s%s%s | REPUTASI: %s%d%%%s | ARMADA: %d KA%n",
                tingkatKesulitan, hari, maxHari, HIJAU, infoModal, RESET, KUNING, reputasi, RESET, armadaKereta.size());
        System.out.printf("  %s%s%s%n", UNGU, infoTarget, RESET);
        System.out.println("================================================================================");
        System.out.println("[GELOMBANG PERMINTAAN PENUMPANG HARI INI]");
        for (int i = 0; i < permintaan.size(); i++) {
            PermintaanPenumpang p = permintaan.get(i);
            String labelAlgo;
            if (p.preferensi == PreferensiRute.TERCEPAT) {
                labelAlgo = "Rute Tercepat (Dijkstra Waktu)";
            } else if (p.preferensi == PreferensiRute.TERMURAH) {
                labelAlgo = "Tarif Termurah (Dijkstra Biaya)";
            } else {
                labelAlgo = "Minim Transit (BFS)";
            }
            System.out.printf("  %d. %d Penumpang: %s -> %s | Preferensi: %s%n",
                    i + 1, p.jumlahPenumpang, p.asal, p.tujuan, labelAlgo);
        }
    }

    private boolean potongModal(double biaya) {
        if (isSandbox) return true;
        if (modal < biaya) {
            System.out.printf(MERAH + "Modal tidak mencukupi! Dibutuhkan Rp%,.0f (Sisa modal: Rp%,.0f)%n" + RESET,
                    biaya, modal);
            return false;
        }
        modal -= biaya;
        return true;
    }

    private void menuCekRute(Scanner sc) {
        jaringanRel.tampilkanPetaVisual();
        System.out.print("Masukkan Kode Stasiun Asal (misal MN): ");
        Stasiun asal = jaringanRel.getStasiun(sc.nextLine().trim());
        System.out.print("Masukkan Kode Stasiun Tujuan (misal KTG): ");
        Stasiun tujuan = jaringanRel.getStasiun(sc.nextLine().trim());

        if (asal == null || tujuan == null) {
            System.out.println(MERAH + "Kode stasiun tidak ditemukan!" + RESET);
            return;
        }

        HasilRute tercepat = pathFinder.cariRuteDijkstra(jaringanRel, asal, tujuan, true);
        HasilRute termurah = pathFinder.cariRuteDijkstra(jaringanRel, asal, tujuan, false);
        HasilRute minTransit = pathFinder.cariRuteBFS(jaringanRel, asal, tujuan);

        System.out.println("\n--- HASIL PERBANDINGAN ALGORITMA PENCARIAN RUTE ---");
        if (tercepat == null) {
            System.out.println(MERAH + "Belum ada jalur rel aktif yang menghubungkan kedua stasiun tersebut!" + RESET);
            return;
        }
        System.out.printf("1. [Dijkstra - Tercepat]   : %s%n   -> Waktu: %d mnt | Tarif Dasar: Rp%,.0f | Transit: %d%n",
                tercepat.formatJalur(), tercepat.getTotalWaktu(), tercepat.getTotalTarif(), tercepat.getJumlahTransit());
        System.out.printf("2. [Dijkstra - Termurah]   : %s%n   -> Waktu: %d mnt | Tarif Dasar: Rp%,.0f | Transit: %d%n",
                termurah.formatJalur(), termurah.getTotalWaktu(), termurah.getTotalTarif(), termurah.getJumlahTransit());
        System.out.printf("3. [BFS - Minim Transit]   : %s%n   -> Waktu: %d mnt | Tarif Dasar: Rp%,.0f | Transit: %d%n",
                minTransit.formatJalur(), minTransit.getTotalWaktu(), minTransit.getTotalTarif(), minTransit.getJumlahTransit());
    }

    private void menuReaktivasiRel(Scanner sc) {
        List<String> nonAktif = jaringanRel.getDaftarRelNonAktif();
        System.out.println("\n=== DAFTAR JALUR REL NON-AKTIF ===");
        if (nonAktif.isEmpty()) {
            System.out.println(HIJAU + "Seluruh jalur rel lama sudah aktif beroperasi!" + RESET);
            return;
        }
        for (int i = 0; i < nonAktif.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + nonAktif.get(i));
        }
        System.out.print("Masukkan Kode Stasiun 1 (misal MN): ");
        String k1 = sc.nextLine().trim().toUpperCase();
        System.out.print("Masukkan Kode Stasiun 2 (misal PO): ");
        String k2 = sc.nextLine().trim().toUpperCase();

        Stasiun s1 = jaringanRel.getStasiun(k1);
        Stasiun s2 = jaringanRel.getStasiun(k2);
        if (s1 == null || s2 == null || jaringanRel.getRel(s1, s2) == null || jaringanRel.sudahTerhubungAktif(k1, k2)) {
            System.out.println(MERAH + "Jalur non-aktif tidak ditemukan atau sudah aktif!" + RESET);
            return;
        }

        if (potongModal(BIAYA_REAKTIVASI_REL)) {
            jaringanRel.aktifkanRelDuaArah(k1, k2);
            System.out.printf(HIJAU + "Jalur %s <---> %s berhasil direaktivasi dan siap dilalui kereta!%n" + RESET, k1, k2);
        }
    }

    private void menuBangunRelBebas(Scanner sc) {
        jaringanRel.tampilkanPetaVisual();
        System.out.println("\n=== BANGUN JALUR REL PINTAS BARU (BEBAS ANTAR-STASIUN) ===");
        System.out.print("Kode Stasiun Asal (misal KTG): ");
        String k1 = sc.nextLine().trim().toUpperCase();
        System.out.print("Kode Stasiun Tujuan (misal BO): ");
        String k2 = sc.nextLine().trim().toUpperCase();

        if (jaringanRel.getStasiun(k1) == null || jaringanRel.getStasiun(k2) == null || k1.equals(k2)) {
            System.out.println(MERAH + "Kode stasiun tidak valid!" + RESET);
            return;
        }
        if (jaringanRel.adaRel(k1, k2)) {
            System.out.println(MERAH + "Jalur rel antar kedua stasiun tersebut sudah ada (cek Menu 3 jika non-aktif)!" + RESET);
            return;
        }

        System.out.print("Estimasi Waktu Tempuh Rel Baru (menit, misal 25): ");
        int waktu = bacaAngka(sc);
        if (waktu <= 0) waktu = 25;
        double tarifBaru = 30_000;

        if (potongModal(BIAYA_BANGUN_REL_BARU)) {
            jaringanRel.bangunRelDuaArah(k1, k2, waktu, tarifBaru);
            System.out.printf(HIJAU + "Jalur baru %s <---> %s (%d mnt | Tarif Rp%,.0f) berhasil dibangun!%n" + RESET,
                    k1, k2, waktu, tarifBaru);
        }
    }

    private void menuBeliKereta(Scanner sc) {
        System.out.println("\n=== BELI ARMADA KERETA BARU ===");
        System.out.printf("1. Kereta Komuter (Kapasitas 160 org | Tarif 1.0x | Ops Rp450rb/hari) - Rp%,.0f%n",
                HARGA_KERETA_KOMUTER);
        System.out.printf("2. Kereta Ekspres (Kapasitas 100 org | 30%% Lebih Cepat | Tarif 1.5x | Ops Rp750rb/hari) - Rp%,.0f%n",
                HARGA_KERETA_EKSPRES);
        System.out.print("Pilih jenis kereta (1-2): ");
        int jenis = bacaAngka(sc);
        if (jenis != 1 && jenis != 2) {
            System.out.println(MERAH + "Pilihan jenis kereta tidak valid!" + RESET);
            return;
        }

        double harga = (jenis == 2) ? HARGA_KERETA_EKSPRES : HARGA_KERETA_KOMUTER;
        System.out.print("Masukkan Nama Kereta Baru (misal Argo Wilis): ");
        String nama = sc.nextLine().trim();
        if (nama.isEmpty()) nama = (jenis == 2) ? "Argo Jatim" : "Komuter Jatim";

        if (potongModal(harga)) {
            String id = String.format("KA-%02d", armadaKereta.size() + 1);
            Kereta baru = (jenis == 2) ? new KeretaEkspres(id, nama) : new KeretaKomuter(id, nama);
            armadaKereta.add(baru);
            System.out.println(HIJAU + "Armada baru berhasil dibeli: " + baru + RESET);
        }
    }

    private void menuTambahPeron(Scanner sc) {
        System.out.print("Masukkan Kode Stasiun yang ingin ditambah peronnya (misal SGU): ");
        String kode = sc.nextLine().trim().toUpperCase();
        Stasiun st = jaringanRel.getStasiun(kode);
        if (st == null) {
            System.out.println(MERAH + "Stasiun tidak ditemukan!" + RESET);
            return;
        }
        if (potongModal(BIAYA_TAMBAH_PERON)) {
            st.tambahPeron();
            System.out.printf(HIJAU + "Kapasitas peron %s berhasil ditambah menjadi %d peron!%n" + RESET,
                    st, st.getKapasitasPeron());
        }
    }

    private void menuJadwal(Scanner sc) {
        manajemenStasiun.tampilkanPapanJadwal();
        System.out.print("\nTambah jadwal keberangkatan baru? (y/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("y")) return;

        System.out.println("Daftar Armada Tersedia:");
        for (int i = 0; i < armadaKereta.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + armadaKereta.get(i));
        }
        System.out.print("Pilih nomor armada: ");
        int idx = bacaAngka(sc) - 1;
        if (idx < 0 || idx >= armadaKereta.size()) {
            System.out.println(MERAH + "Nomor armada tidak valid!" + RESET);
            return;
        }

        System.out.print("Kode Stasiun Asal: ");
        Stasiun asal = jaringanRel.getStasiun(sc.nextLine().trim());
        System.out.print("Kode Stasiun Tujuan: ");
        Stasiun tujuan = jaringanRel.getStasiun(sc.nextLine().trim());
        System.out.print("Jam Berangkat (0-23): ");
        int jam = bacaAngka(sc);
        System.out.print("Menit Berangkat (0-59): ");
        int menit = bacaAngka(sc);

        if (asal == null || tujuan == null || asal.equals(tujuan) || jam < 0 || jam > 23 || menit < 0 || menit > 59) {
            System.out.println(MERAH + "Data jadwal tidak valid!" + RESET);
            return;
        }

        manajemenStasiun.tambahJadwal(new JadwalKereta(armadaKereta.get(idx), asal, tujuan, (jam * 60) + menit));
        System.out.println(HIJAU + "Jadwal ditambahkan dan otomatis diurutkan menggunakan Insertion Sort!" + RESET);
        manajemenStasiun.tampilkanPapanJadwal();
    }

    private void eksekusiAkhirHari(List<PermintaanPenumpang> permintaan) {
        System.out.println("\n" + BIRU + ">>> MENJALANKAN SIMULASI OPERASIONAL HARI KE-" + hari + " <<<" + RESET);
        for (Stasiun s : jaringanRel.getSemuaStasiun()) {
            s.resetPeronHarian();
        }

        double totalPendapatanTiket = 0;

        for (int i = 0; i < permintaan.size(); i++) {
            PermintaanPenumpang p = permintaan.get(i);
            // Gunakan armada terbaik/bergiliran secara optimal (prioritaskan Ekspres untuk rute TERCEPAT)
            Kereta kaDipakai = pilihArmadaOptimal(p, i);

            // 1. Proses antrean peron menggunakan Queue FIFO
            boolean peronPenuh = manajemenStasiun.prosesAntreanPeron(p.asal, kaDipakai);

            // 2. Hitung rute menggunakan Dijkstra atau BFS sesuai preferensi penumpang
            HasilRute rute;
            String namaAlgo;
            if (p.preferensi == PreferensiRute.TERCEPAT) {
                rute = pathFinder.cariRuteDijkstra(jaringanRel, p.asal, p.tujuan, true);
                namaAlgo = "Dijkstra-Waktu";
            } else if (p.preferensi == PreferensiRute.TERMURAH) {
                rute = pathFinder.cariRuteDijkstra(jaringanRel, p.asal, p.tujuan, false);
                namaAlgo = "Dijkstra-Tarif";
            } else {
                rute = pathFinder.cariRuteBFS(jaringanRel, p.asal, p.tujuan);
                namaAlgo = "BFS-MinTransit";
            }

            if (rute != null) {
                int terangkut = Math.min(p.jumlahPenumpang, kaDipakai.getKapasitasPenumpang());
                int waktuAktual = kaDipakai.hitungWaktuTempuh(rute.getTotalWaktu());
                double tarifPerOrg = kaDipakai.hitungTarif(rute.getTotalTarif());
                double pendapatan = terangkut * tarifPerOrg;
                totalPendapatanTiket += pendapatan;

                System.out.printf("  * [%s] %s (%s): %d/%d org | Waktu: %d mnt | +Rp%,.0f%n",
                        namaAlgo, rute.formatJalur(), kaDipakai.getId(),
                        terangkut, p.jumlahPenumpang, waktuAktual, pendapatan);

                // Evaluasi Reputasi berdasarkan efisiensi waktu & kapasitas angkut
                if (waktuAktual > 260 || peronPenuh) {
                    reputasi = Math.max(0, reputasi - 3);
                    System.out.println(KUNING + "    [!] Perjalanan lama (>260 mnt) / peron padat -> Reputasi -3%" + RESET);
                } else {
                    reputasi = Math.min(100, reputasi + 2);
                }
            }
        }

        double totalBiayaOps = 0;
        for (Kereta k : armadaKereta) {
            totalBiayaOps += k.getBiayaOperasionalHarian();
        }

        double profitBersih = totalPendapatanTiket - totalBiayaOps;
        if (!isSandbox) {
            modal += profitBersih;
        }

        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("  Total Pendapatan Tiket  : +Rp%,.0f%n", totalPendapatanTiket);
        System.out.printf("  Total Biaya Operasional : -Rp%,.0f (%d Armada)%n", totalBiayaOps, armadaKereta.size());
        System.out.printf("  Profit Bersih Hari Ini  : %sRp%,.0f%s%n",
                profitBersih >= 0 ? HIJAU : MERAH, profitBersih, RESET);
    }

    private Kereta pilihArmadaOptimal(PermintaanPenumpang p, int urutan) {
        if (p.preferensi == PreferensiRute.TERCEPAT) {
            for (Kereta k : armadaKereta) {
                if (k instanceof KeretaEkspres) return k;
            }
        }
        return armadaKereta.get(urutan % armadaKereta.size());
    }

    private void tampilkanHasilAkhir() {
        System.out.println("\n================================================================================");
        if (isSandbox) {
            System.out.println(HIJAU + "  SIMULASI SANDBOX SELESAI! Terima kasih telah menguji algoritma MetroTycoon." + RESET);
        } else if (modal >= targetModal && reputasi >= targetReputasi) {
            System.out.printf(HIJAU + "  SELAMAT! ANDA MEMENANGKAN METRO TYCOON (MODE %s)!%n" + RESET, tingkatKesulitan);
        } else {
            System.out.printf(MERAH + "  GAME OVER (MODE %s)! Target perusahaan belum tercapai.%n" + RESET, tingkatKesulitan);
        }

        if (!isSandbox) {
            System.out.printf("  Modal Akhir : Rp%,.0f (Target: Rp%,.0f)%n", modal, targetModal);
            System.out.printf("  Reputasi    : %d%% (Target: >= %d%%)%n", reputasi, targetReputasi);
        }
        System.out.println("================================================================================");
    }

    private int bacaAngka(Scanner sc) {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static void main(String[] args) {
        MetroTycoonApp app = new MetroTycoonApp();
        app.jalankanGame();
    }
}

/*
HOW TO RUN
javac -d bin src/metrotycoon/model/*.java src/metrotycoon/graph/*.java src/metrotycoon/service/*.java src/metrotycoon/app/*.java
java -cp bin metrotycoon.app.MetroTycoonApp
*/