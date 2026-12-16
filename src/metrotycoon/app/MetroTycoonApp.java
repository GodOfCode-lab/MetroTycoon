package metrotycoon.app;

import java.util.*;
import metrotycoon.graph.HasilRute;
import metrotycoon.graph.JaringanRel;
import metrotycoon.graph.PathFinder;
import metrotycoon.model.*;
import metrotycoon.service.ManajemenStasiun;

public class MetroTycoonApp {
    // Kode warna ANSI terminal VS Code
    private static final String RESET = "\u001B[0m";
    private static final String HIJAU = "\u001B[32m";
    private static final String KUNING = "\u001B[33m";
    private static final String MERAH = "\u001B[31m";
    private static final String BIRU = "\u001B[36m";
    private static final String UNGU = "\u001B[35m";

    private JaringanRel jaringanRel;
    private PathFinder pathFinder;
    private ManajemenStasiun manajemenStasiun;
    private List<Kereta> armadaKereta;
    private Random random;

    // Variabel Ekonomi Dinamis sesuai Tingkat Kesulitan
    private String tingkatKesulitan = "MEDIUM";
    private boolean isSandbox = false;
    private int hari = 1;
    private final int maxHari = 10;

    private double modal;
    private double targetModal;
    private int reputasi = 85;
    private int targetReputasi;
    private int batasReputasiKalah;

    // Biaya Infrastruktur & Armada yang Menyesuaikan Tingkat Kesulitan
    private double biayaUbahRute;
    private double biayaReaktivasiRel;
    private double biayaBangunRelBaru;
    private double hargaKeretaKomuter;
    private double hargaKeretaEkspres;
    private double biayaTambahPeron;

    private enum PreferensiRute {
        TERCEPAT,     // Dijkstra (bobot waktuMenit)
        TERMURAH,     // Dijkstra (bobot tarifDasar)
        MIN_TRANSIT   // BFS (jumlah transit paling sedikit)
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

        // 2. Bangun Jalur Rel Utama Aktif (Tarif dasar realistis: Rp 20.000 - Rp 65.000 per segmen)
        jaringanRel.bangunRelDuaArah("MN",  "KTS", 62, 50_000);
        jaringanRel.bangunRelDuaArah("KTS", "KD",  37, 25_000);
        jaringanRel.bangunRelDuaArah("KD",  "BL",  88, 35_000);
        jaringanRel.bangunRelDuaArah("BL",  "ML",  140, 55_000);
        jaringanRel.bangunRelDuaArah("ML",  "BG",  72, 45_000);

        jaringanRel.bangunRelDuaArah("KTS", "MR",  37, 30_000);
        jaringanRel.bangunRelDuaArah("MR",  "WO",  31, 35_000);
        jaringanRel.bangunRelDuaArah("WO",  "SGU", 10, 20_000);
        jaringanRel.bangunRelDuaArah("SGU", "SB",  12, 20_000);
        jaringanRel.bangunRelDuaArah("SB",  "SBI", 10, 20_000);
        jaringanRel.bangunRelDuaArah("SBI", "BJ",  95, 65_000);

        jaringanRel.bangunRelDuaArah("WO",  "SDA", 25, 25_000);
        jaringanRel.bangunRelDuaArah("SDA", "BG",  28, 25_000);
        jaringanRel.bangunRelDuaArah("BG",  "PB",  55, 45_000);
        jaringanRel.bangunRelDuaArah("PB",  "KK",  40, 35_000);
        jaringanRel.bangunRelDuaArah("KK",  "JR",  65, 50_000);
        jaringanRel.bangunRelDuaArah("JR",  "KLT", 25, 25_000);
        jaringanRel.bangunRelDuaArah("KLT", "BWI", 85, 65_000);
        jaringanRel.bangunRelDuaArah("BWI", "KTG", 18, 20_000);

        // 3. Tambahkan 3 Jalur Rel NON-AKTIF (Bisa direaktivasi di Menu 4)
        jaringanRel.tambahRelNonAktifDuaArah("MN",  "PO", 35, 35_000);
        jaringanRel.tambahRelNonAktifDuaArah("KK",  "LM", 25, 30_000);
        jaringanRel.tambahRelNonAktifDuaArah("KLT", "BO", 30, 35_000);

        // 4. Berikan 2 Armada Modal Awal (1 Komuter & 1 Ekspres) TANPA RUTE (Pemain memilih sendiri)
        Kereta ka1 = new KeretaKomuter("KA-01", "Dhoho Komuter");
        Kereta ka2 = new KeretaEkspres("KA-02", "Argo Wilis Ekspres");
        armadaKereta.add(ka1);
        armadaKereta.add(ka2);
    }

    private void pilihTingkatKesulitan(Scanner sc) {
        System.out.println(BIRU + "================================================================================" + RESET);
        System.out.println(BIRU + "              METRO TYCOON: SIMULASI PERKERETAAPIAN JAWA TIMUR                  " + RESET);
        System.out.println(BIRU + "================================================================================" + RESET);
        System.out.println("Pilih Tingkat Kesulitan Permainan:");
        System.out.println("  1. EASY    | Modal: Rp 15.000.000 | Target: Rp 100.000.000 | Reputasi >= 80%");
        System.out.println("  2. MEDIUM  | Modal: Rp 10.000.000 | Target: Rp 150.000.000 | Reputasi >= 90%");
        System.out.println("  3. HARD    | Modal: Rp  7.500.000 | Target: Rp 200.000.000 | Reputasi >= 95%");
        System.out.println("  4. SANDBOX | Modal: UNLIMITED     | Bebas Uji Algoritma (Dijkstra, BFS, Sort)");
        System.out.print("Masukkan pilihan (1-4): ");

        int pilihan = bacaAngka(sc);
        switch (pilihan) {
            case 1:
                tingkatKesulitan = "EASY";
                modal = 15_000_000;
                targetModal = 100_000_000;
                targetReputasi = 80;
                batasReputasiKalah = 40;
                reputasi = 85;
                biayaUbahRute = 2_000_000;
                biayaReaktivasiRel = 3_000_000;
                biayaBangunRelBaru = 6_000_000;
                hargaKeretaKomuter = 5_000_000;
                hargaKeretaEkspres = 8_500_000;
                biayaTambahPeron = 2_000_000;
                break;
            case 3:
                tingkatKesulitan = "HARD";
                modal = 7_500_000;
                targetModal = 200_000_000;
                targetReputasi = 95;
                batasReputasiKalah = 65;
                reputasi = 85;
                biayaUbahRute = 5_000_000;
                biayaReaktivasiRel = 6_000_000;
                biayaBangunRelBaru = 12_000_000;
                hargaKeretaKomuter = 8_000_000;
                hargaKeretaEkspres = 14_000_000;
                biayaTambahPeron = 4_000_000;
                break;
            case 4:
                tingkatKesulitan = "SANDBOX";
                isSandbox = true;
                modal = Double.POSITIVE_INFINITY;
                targetModal = 0;
                targetReputasi = 0;
                batasReputasiKalah = -1;
                reputasi = 100;
                biayaUbahRute = 0;
                biayaReaktivasiRel = 0;
                biayaBangunRelBaru = 0;
                hargaKeretaKomuter = 0;
                hargaKeretaEkspres = 0;
                biayaTambahPeron = 0;
                break;
            case 2:
            default:
                tingkatKesulitan = "MEDIUM";
                modal = 10_000_000;
                targetModal = 150_000_000;
                targetReputasi = 90;
                batasReputasiKalah = 50;
                reputasi = 85;
                biayaUbahRute = 3_500_000;
                biayaReaktivasiRel = 4_500_000;
                biayaBangunRelBaru = 8_500_000;
                hargaKeretaKomuter = 6_500_000;
                hargaKeretaEkspres = 11_000_000;
                biayaTambahPeron = 3_000_000;
                break;
        }

        System.out.println(HIJAU + "\nMode dipilih: [" + tingkatKesulitan + "]" + RESET);
        System.out.println("Anda dibekali 2 Armada Awal (KA-01 Komuter & KA-02 Ekspres).");
        System.out.println(KUNING + "TIPS: Atur rute pertama kali untuk kedua kereta secara GRATIS di Menu [2] sebelum memulai hari!" + RESET);
    }

    private List<PermintaanPenumpang> bangkitkanPermintaanHarian() {
        List<Stasiun> stasiunTerhubung = new ArrayList<>();
        for (Stasiun s : jaringanRel.getSemuaStasiun()) {
            for (JalurRel r : jaringanRel.getTetangga(s)) {
                if (r.isAktif()) {
                    stasiunTerhubung.add(s);
                    break;
                }
            }
        }

        List<PermintaanPenumpang> daftar = new ArrayList<>();
        PreferensiRute[] semuaPref = PreferensiRute.values();

        // 3 Gelombang Penumpang per hari (90 - 170 penumpang per gelombang)
        for (int i = 0; i < 3; i++) {
            Stasiun asal = stasiunTerhubung.get(random.nextInt(stasiunTerhubung.size()));
            Stasiun tujuan;
            do {
                tujuan = stasiunTerhubung.get(random.nextInt(stasiunTerhubung.size()));
            } while (tujuan.equals(asal));

            int penumpang = 90 + random.nextInt(81); // 90 - 170 penumpang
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
                System.out.printf("2. Atur / Ubah Rute Tetap Armada (Rute Pertama GRATIS | Ubah Rute: Rp%,.0f)%n", biayaUbahRute);
                System.out.println("3. Uji Simulasi Perbandingan Jalur (Dijkstra vs BFS)");
                System.out.printf("4. Reaktivasi Jalur Rel Non-Aktif (Biaya: Rp%,.0f)%n", biayaReaktivasiRel);
                System.out.printf("5. Bangun Jalur Rel Pintas Baru Bebas Antar-Stasiun (Biaya: Rp%,.0f)%n", biayaBangunRelBaru);
                System.out.printf("6. Beli Armada Kereta Baru (Komuter Rp%,.0f | Ekspres Rp%,.0f)%n",
                        hargaKeretaKomuter, hargaKeretaEkspres);
                System.out.printf("7. Tambah Kapasitas Peron Stasiun (Biaya: Rp%,.0f)%n", biayaTambahPeron);
                System.out.println("8. Kelola & Urutkan Papan Jadwal (Insertion Sort)");
                System.out.println("9. Jalankan Operasional & Akhiri Hari Ini ->");
                System.out.println("0. Keluar Permainan");
                System.out.print("Pilih menu (0-9): ");

                int pilihan = bacaAngka(sc);
                switch (pilihan) {
                    case 1:
                        jaringanRel.tampilkanPetaVisual();
                        break;
                    case 2:
                        menuAturRuteArmada(sc);
                        break;
                    case 3:
                        menuCekRute(sc);
                        break;
                    case 4:
                        menuReaktivasiRel(sc);
                        break;
                    case 5:
                        menuBangunRelBebas(sc);
                        break;
                    case 6:
                        menuBeliKereta(sc);
                        break;
                    case 7:
                        menuTambahPeron(sc);
                        break;
                    case 8:
                        menuJadwal(sc);
                        break;
                    case 9:
                        if (konfirmasiSebelumAkhiriHari(sc)) {
                            eksekusiAkhirHari(permintaanHariIni);
                            hariSelesai = true;
                            hari++;
                        }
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
        System.out.printf("  [%s] HARI KE-%d/%d | MODAL: %s%s%s | REPUTASI: %s%d%%%s%n",
                tingkatKesulitan, hari, maxHari, HIJAU, infoModal, RESET, KUNING, reputasi, RESET);
        System.out.printf("  %s%s%s%n", UNGU, infoTarget, RESET);
        System.out.println("================================================================================");
        System.out.println("[STATUS ARMADA & RUTE TETAP AKTIF]");
        for (Kereta k : armadaKereta) {
            String warnaRute = k.punyaRute() ? HIJAU : MERAH;
            System.out.printf("  * %-35s -> Rute: %s%s%s%n",
                    k.getId() + " " + k.getNama() + " (" + k.getJenis() + ")",
                    warnaRute, k.getRingkasanRute(), RESET);
        }

        System.out.println("\n[GELOMBANG PERMINTAAN PENUMPANG HARI INI]");
        for (int i = 0; i < permintaan.size(); i++) {
            PermintaanPenumpang p = permintaan.get(i);
            String labelAlgo = (p.preferensi == PreferensiRute.TERCEPAT) ? "Rute Tercepat (Dijkstra Waktu)"
                    : (p.preferensi == PreferensiRute.TERMURAH) ? "Tarif Termurah (Dijkstra Biaya)"
                    : "Minim Transit (BFS)";
            System.out.printf("  %d. %d Penumpang: %s -> %s | Preferensi: %s%n",
                    i + 1, p.jumlahPenumpang, p.asal, p.tujuan, labelAlgo);
        }
    }

    private boolean potongModal(double biaya) {
        if (isSandbox || biaya <= 0) return true;
        if (modal < biaya) {
            System.out.printf(MERAH + "Modal tidak mencukupi! Dibutuhkan Rp%,.0f (Sisa modal: Rp%,.0f)%n" + RESET,
                    biaya, modal);
            return false;
        }
        modal -= biaya;
        return true;
    }

    // FITUR UTAMA BARU: Pemain memilih sendiri rute kereta dari rekomendasi Dijkstra & BFS
    private void menuAturRuteArmada(Scanner sc) {
        System.out.println("\n=== ATUR / UBAH RUTE TETAP ARMADA ===");
        for (int i = 0; i < armadaKereta.size(); i++) {
            Kereta k = armadaKereta.get(i);
            String statusBiaya = k.punyaRute()
                    ? String.format("Biaya Ubah Rute: Rp%,.0f", biayaUbahRute)
                    : "Penetapan Awal: GRATIS (Rp 0)";
            System.out.printf("  %d. %s [%s]%n     Rute Saat Ini: %s%n",
                    i + 1, k.toString(), statusBiaya, k.getRingkasanRute());
        }

        System.out.print("Pilih nomor armada (0 untuk batal): ");
        int idx = bacaAngka(sc) - 1;
        if (idx < 0 || idx >= armadaKereta.size()) return;

        Kereta dipilih = armadaKereta.get(idx);
        boolean sudahPunyaRute = dipilih.punyaRute();
        double biaya = sudahPunyaRute ? biayaUbahRute : 0;

        if (!isSandbox && sudahPunyaRute && modal < biaya) {
            System.out.printf(MERAH + "Modal tidak cukup untuk mengubah rute! Butuh Rp%,.0f (Modal: Rp%,.0f)%n" + RESET,
                    biaya, modal);
            return;
        }

        jaringanRel.tampilkanPetaVisual();
        System.out.print("Masukkan Kode Stasiun Awal Rute (misal ML): ");
        Stasiun asal = jaringanRel.getStasiun(sc.nextLine().trim());
        System.out.print("Masukkan Kode Stasiun Akhir Rute (misal KTS): ");
        Stasiun tujuan = jaringanRel.getStasiun(sc.nextLine().trim());

        if (asal == null || tujuan == null || asal.equals(tujuan)) {
            System.out.println(MERAH + "Kode stasiun awal/akhir tidak valid!" + RESET);
            return;
        }

        HasilRute ruteWaktu = pathFinder.cariRuteDijkstra(jaringanRel, asal, tujuan, true);
        HasilRute ruteTarif = pathFinder.cariRuteDijkstra(jaringanRel, asal, tujuan, false);
        HasilRute ruteBFS = pathFinder.cariRuteBFS(jaringanRel, asal, tujuan);

        if (ruteWaktu == null) {
            System.out.println(MERAH + "Belum ada jalur rel aktif yang menghubungkan kedua stasiun tersebut!" + RESET);
            return;
        }

        System.out.println("\n--- REKOMENDASI JALUR DARI SISTEM UNTUK " + dipilih.getId() + " (" + dipilih.getJenis() + ") ---");
        System.out.printf("  1. [Dijkstra - Waktu Tercepat] : %s%n     -> Waktu Aktual Kereta: %d mnt | Harga Tiket Penumpang: Rp%,.0f | Transit: %d stasiun%n",
                ruteWaktu.formatJalur(),
                dipilih.hitungWaktuTempuh(ruteWaktu.getTotalWaktu()),
                dipilih.hitungTarif(ruteWaktu.getTotalTarif()),
                ruteWaktu.getJumlahTransit());

        System.out.printf("  2. [Dijkstra - Tarif Termurah] : %s%n     -> Waktu Aktual Kereta: %d mnt | Harga Tiket Penumpang: Rp%,.0f | Transit: %d stasiun%n",
                ruteTarif.formatJalur(),
                dipilih.hitungWaktuTempuh(ruteTarif.getTotalWaktu()),
                dipilih.hitungTarif(ruteTarif.getTotalTarif()),
                ruteTarif.getJumlahTransit());

        System.out.printf("  3. [BFS - Minim Transit]       : %s%n     -> Waktu Aktual Kereta: %d mnt | Harga Tiket Penumpang: Rp%,.0f | Transit: %d stasiun%n",
                ruteBFS.formatJalur(),
                dipilih.hitungWaktuTempuh(ruteBFS.getTotalWaktu()),
                dipilih.hitungTarif(ruteBFS.getTotalTarif()),
                ruteBFS.getJumlahTransit());

        System.out.print("Pilih jalur tetap yang akan dikunci (1-3, atau 0 untuk batal): ");
        int pilihJalur = bacaAngka(sc);

        HasilRute ruteFinal;
        String labelMetode;
        if (pilihJalur == 1) {
            ruteFinal = ruteWaktu;
            labelMetode = "Dijkstra-Tercepat";
        } else if (pilihJalur == 2) {
            ruteFinal = ruteTarif;
            labelMetode = "Dijkstra-Termurah";
        } else if (pilihJalur == 3) {
            ruteFinal = ruteBFS;
            labelMetode = "BFS-MinTransit";
        } else {
            System.out.println("Pengaturan rute dibatalkan.");
            return;
        }

        if (potongModal(biaya)) {
            dipilih.setRuteTetap(ruteFinal.getJalur(), ruteFinal.getTotalWaktu(), ruteFinal.getTotalTarif(), labelMetode);
            // Tambahkan otomatis ke papan jadwal & urutkan dengan Insertion Sort
            int jamOtomatis = 360 + (idx * 90); // 06:00, 07:30, dst.
            manajemenStasiun.tambahJadwal(new JadwalKereta(dipilih, asal, tujuan, jamOtomatis));

            if (sudahPunyaRute && biaya > 0) {
                System.out.printf(HIJAU + "Rute %s berhasil diubah (Biaya perubahan rute: -Rp%,.0f)!%n" + RESET,
                        dipilih.getId(), biaya);
            } else {
                System.out.printf(HIJAU + "Rute awal %s berhasil ditetapkan (GRATIS)!%n" + RESET, dipilih.getId());
            }
            System.out.println("Rute Aktif Sekarang: " + dipilih.getRingkasanRute());
        }
    }

    private void menuCekRute(Scanner sc) {
        jaringanRel.tampilkanPetaVisual();
        System.out.print("Masukkan Kode Stasiun Asal (misal ML): ");
        Stasiun asal = jaringanRel.getStasiun(sc.nextLine().trim());
        System.out.print("Masukkan Kode Stasiun Tujuan (misal KTS): ");
        Stasiun tujuan = jaringanRel.getStasiun(sc.nextLine().trim());

        if (asal == null || tujuan == null) {
            System.out.println(MERAH + "Kode stasiun tidak ditemukan!" + RESET);
            return;
        }

        HasilRute tercepat = pathFinder.cariRuteDijkstra(jaringanRel, asal, tujuan, true);
        HasilRute termurah = pathFinder.cariRuteDijkstra(jaringanRel, asal, tujuan, false);
        HasilRute minTransit = pathFinder.cariRuteBFS(jaringanRel, asal, tujuan);

        System.out.println("\n--- HASIL SIMULASI ALGORITMA PENCARIAN RUTE ---");
        if (tercepat == null) {
            System.out.println(MERAH + "Belum ada jalur rel aktif yang menghubungkan kedua stasiun tersebut!" + RESET);
            return;
        }
        System.out.printf("1. [Dijkstra - Tercepat] : %s | Waktu Dasar: %d mnt | Tarif Dasar: Rp%,.0f | Transit: %d%n",
                tercepat.formatJalur(), tercepat.getTotalWaktu(), tercepat.getTotalTarif(), tercepat.getJumlahTransit());
        System.out.printf("2. [Dijkstra - Termurah] : %s | Waktu Dasar: %d mnt | Tarif Dasar: Rp%,.0f | Transit: %d%n",
                termurah.formatJalur(), termurah.getTotalWaktu(), termurah.getTotalTarif(), termurah.getJumlahTransit());
        System.out.printf("3. [BFS - Minim Transit] : %s | Waktu Dasar: %d mnt | Tarif Dasar: Rp%,.0f | Transit: %d%n",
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

        if (potongModal(biayaReaktivasiRel)) {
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
            System.out.println(MERAH + "Jalur rel antar kedua stasiun tersebut sudah ada!" + RESET);
            return;
        }

        System.out.print("Estimasi Waktu Tempuh Rel Baru (menit, misal 25): ");
        int waktu = bacaAngka(sc);
        if (waktu <= 0) waktu = 25;
        double tarifBaru = 40_000;

        if (potongModal(biayaBangunRelBaru)) {
            jaringanRel.bangunRelDuaArah(k1, k2, waktu, tarifBaru);
            System.out.printf(HIJAU + "Jalur baru %s <---> %s (%d mnt | Tarif Rp%,.0f) berhasil dibangun!%n" + RESET,
                    k1, k2, waktu, tarifBaru);
        }
    }

    private void menuBeliKereta(Scanner sc) {
        System.out.println("\n=== BELI ARMADA KERETA BARU ===");
        System.out.printf("1. Kereta Komuter (Kap. 160 org | Tarif 1.0x | Ops Rp800rb/hari) - Rp%,.0f%n", hargaKeretaKomuter);
        System.out.printf("2. Kereta Ekspres (Kap. 100 org | 30%% Lebih Cepat | Tarif 1.6x | Ops Rp1,4jt/hari) - Rp%,.0f%n", hargaKeretaEkspres);
        System.out.print("Pilih jenis kereta (1-2): ");
        int jenis = bacaAngka(sc);
        if (jenis != 1 && jenis != 2) {
            System.out.println(MERAH + "Pilihan jenis kereta tidak valid!" + RESET);
            return;
        }

        double harga = (jenis == 2) ? hargaKeretaEkspres : hargaKeretaKomuter;
        System.out.print("Masukkan Nama Kereta Baru (misal Logawa / Penataran): ");
        String nama = sc.nextLine().trim();
        if (nama.isEmpty()) nama = (jenis == 2) ? "Argo Jatim" : "Komuter Jatim";

        if (potongModal(harga)) {
            String id = String.format("KA-%02d", armadaKereta.size() + 1);
            Kereta baru = (jenis == 2) ? new KeretaEkspres(id, nama) : new KeretaKomuter(id, nama);
            armadaKereta.add(baru);
            System.out.println(HIJAU + "Armada baru berhasil dibeli: " + baru + RESET);
            System.out.println(KUNING + "Jangan lupa atur rute awal kereta baru ini di Menu [2] (GRATIS)!" + RESET);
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
        if (potongModal(biayaTambahPeron)) {
            st.tambahPeron();
            System.out.printf(HIJAU + "Kapasitas peron %s berhasil ditambah menjadi %d peron!%n" + RESET,
                    st, st.getKapasitasPeron());
        }
    }

    private void menuJadwal(Scanner sc) {
        manajemenStasiun.tampilkanPapanJadwal();
        System.out.print("\nTambah jadwal keberangkatan manual? (y/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("y")) return;

        for (int i = 0; i < armadaKereta.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + armadaKereta.get(i));
        }
        System.out.print("Pilih nomor armada: ");
        int idx = bacaAngka(sc) - 1;
        if (idx < 0 || idx >= armadaKereta.size()) return;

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
        System.out.println(HIJAU + "Jadwal ditambahkan dan otomatis diurutkan dengan Insertion Sort!" + RESET);
        manajemenStasiun.tampilkanPapanJadwal();
    }

    private boolean konfirmasiSebelumAkhiriHari(Scanner sc) {
        boolean adaYangBelumPunyaRute = false;
        for (Kereta k : armadaKereta) {
            if (!k.punyaRute()) {
                adaYangBelumPunyaRute = true;
                break;
            }
        }
        if (adaYangBelumPunyaRute) {
            System.out.print(KUNING + "[PERINGATAN] Masih ada armada kereta yang BELUM memiliki rute (tidak akan menghasilkan pendapatan). Tetap lanjut akhiri hari? (y/n): " + RESET);
            return sc.nextLine().trim().equalsIgnoreCase("y");
        }
        return true;
    }

    private void eksekusiAkhirHari(List<PermintaanPenumpang> permintaan) {
        System.out.println("\n" + BIRU + ">>> MENJALANKAN SIMULASI OPERASIONAL HARI KE-" + hari + " <<<" + RESET);
        for (Stasiun s : jaringanRel.getSemuaStasiun()) {
            s.resetPeronHarian();
        }

        double totalPendapatanTiket = 0;

        // 1. Pendapatan Reguler dari Rute Tetap yang Dipilih Pemain (2 kali perjalanan PP per hari)
        System.out.println("[1. OPERASIONAL RUTE TETAP ARMADA]");
        for (Kereta k : armadaKereta) {
            if (!k.punyaRute()) {
                System.out.printf("  - %s (%s): IDLE di dipo (Belum diatur rutenya -> Rp 0)%n", k.getId(), k.getNama());
                continue;
            }
            Stasiun stAwal = k.getRuteTetap().get(0);
            boolean peronPenuh = manajemenStasiun.prosesAntreanPeron(stAwal, k);

            // Okupansi penumpang reguler rute tetap (65% - 95% kapasitas, pulang-pergi)
            double faktorOkupansi = 0.65 + (random.nextDouble() * 0.30);
            int penumpangPP = (int) Math.round(k.getKapasitasPenumpang() * faktorOkupansi * 2);
            double hargaTiket = k.hitungTarif(k.getTarifRuteDasar());
            double pendapatanArmada = penumpangPP * hargaTiket;
            totalPendapatanTiket += pendapatanArmada;

            System.out.printf("  * %s [%s]: %d penumpang PP | Tiket Rp%,.0f -> +Rp%,.0f%n",
                    k.getId(), k.getMetodePemilihanRute(), penumpangPP, hargaTiket, pendapatanArmada);

            if (peronPenuh) {
                reputasi = Math.max(0, reputasi - 2);
            }
        }

        // 2. Layanan Gelombang Permintaan Penumpang Harian (Bonus Pendapatan & Reputasi)
        System.out.println("\n[2. LAYANAN GELOMBANG PERMINTAAN PENUMPANG HARIAN]");
        for (PermintaanPenumpang p : permintaan) {
            HasilRute ruteIdeal = (p.preferensi == PreferensiRute.TERCEPAT)
                    ? pathFinder.cariRuteDijkstra(jaringanRel, p.asal, p.tujuan, true)
                    : (p.preferensi == PreferensiRute.TERMURAH)
                    ? pathFinder.cariRuteDijkstra(jaringanRel, p.asal, p.tujuan, false)
                    : pathFinder.cariRuteBFS(jaringanRel, p.asal, p.tujuan);

            // Cek apakah ada armada pemain yang rutenya mencakup segmen asal -> tujuan ini
            Kereta kaMelayani = null;
            for (Kereta k : armadaKereta) {
                if (k.melayaniSegmen(p.asal, p.tujuan)) {
                    kaMelayani = k;
                    break;
                }
            }

            if (kaMelayani != null && ruteIdeal != null) {
                int terangkut = Math.min(p.jumlahPenumpang, kaMelayani.getKapasitasPenumpang());
                double bonusTiket = terangkut * kaMelayani.hitungTarif(ruteIdeal.getTotalTarif());
                totalPendapatanTiket += bonusTiket;
                reputasi = Math.min(100, reputasi + 3);

                System.out.printf("  * [TERLAYANI oleh %s] %s -> %s: %d/%d org -> +Rp%,.0f (Reputasi +3%%)%n",
                        kaMelayani.getId(), p.asal.getKode(), p.tujuan.getKode(),
                        terangkut, p.jumlahPenumpang, bonusTiket);
            } else {
                // Jika tidak ada rute tetap langsung yang mencakup kota tersebut, dilayani kereta carter terbatas
                int terangkutSebagian = (int) (p.jumlahPenumpang * 0.35);
                double tarifEst = (ruteIdeal != null) ? ruteIdeal.getTotalTarif() : 50_000;
                double pendapatanCarter = terangkutSebagian * tarifEst;
                totalPendapatanTiket += pendapatanCarter;
                reputasi = Math.max(0, reputasi - 2);

                System.out.printf("  * [RUTE BELUM TERCAKUP] %s -> %s: hanya %d/%d org terangkut -> +Rp%,.0f (Reputasi -2%%)%n",
                        p.asal.getKode(), p.tujuan.getKode(), terangkutSebagian, p.jumlahPenumpang, pendapatanCarter);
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