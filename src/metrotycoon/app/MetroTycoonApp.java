package metrotycoon.app;

import java.util.*;
import metrotycoon.graph.HasilRute;
import metrotycoon.graph.JaringanRel;
import metrotycoon.graph.PathFinder;
import metrotycoon.model.*;
import metrotycoon.service.ManajemenStasiun;

public class MetroTycoonApp {
    private static final String RESET = "\u001B[0m";
    private static final String HIJAU = "\u001B[32m";
    private static final String KUNING = "\u001B[33m";
    private static final String MERAH = "\u001B[31m";
    private static final String BIRU = "\u001B[36m";

    private JaringanRel jaringanRel;
    private PathFinder pathFinder;
    private ManajemenStasiun manajemenStasiun;
    private List<Kereta> armadaKereta;
    private Random random;

    private int hari = 1;
    private final int maxHari = 10;
    private double modal = 6_000_000;
    private final double targetModal = 15_000_000;
    private int reputasi = 80;

    private static class PermintaanPenumpang {
        Stasiun asal;
        Stasiun tujuan;
        int jumlahPenumpang;
        boolean inginTercepat; // true = Dijkstra, false = BFS (Minim Transit)

        PermintaanPenumpang(Stasiun asal, Stasiun tujuan, int jumlahPenumpang, boolean inginTercepat) {
            this.asal = asal;
            this.tujuan = tujuan;
            this.jumlahPenumpang = jumlahPenumpang;
            this.inginTercepat = inginTercepat;
        }
    }

    public MetroTycoonApp() {
        jaringanRel = new JaringanRel();
        pathFinder = new PathFinder();
        manajemenStasiun = new ManajemenStasiun();
        armadaKereta = new ArrayList<>();
        random = new Random();
        inisialisasiDunia();
    }

    private void inisialisasiDunia() {
        // 1. Daftarkan 22 Stasiun Aktif Jawa Timur (Kelas Besar, Percabangan & 3 Stasiun Jalur Non-Aktif)
        // Daop 7 Madiun
        Stasiun mn  = new Stasiun("MN",  "Madiun", 3);
        Stasiun po  = new Stasiun("PO",  "Ponorogo", 2);
        Stasiun kts = new Stasiun("KTS", "Kertosono", 2);
        Stasiun kd  = new Stasiun("KD",  "Kediri", 2);
        Stasiun bl  = new Stasiun("BL",  "Blitar", 2);

        // Daop 8 Surabaya
        Stasiun bj  = new Stasiun("BJ",  "Bojonegoro", 2);
        Stasiun sbi = new Stasiun("SBI", "Surabaya Pasarturi", 3);
        Stasiun sb  = new Stasiun("SB",  "Surabaya Kota", 2);
        Stasiun sgu = new Stasiun("SGU", "Surabaya Gubeng", 4);
        Stasiun wo  = new Stasiun("WO",  "Wonokromo", 2);
        Stasiun mr  = new Stasiun("MR",  "Mojokerto", 2);
        Stasiun sda = new Stasiun("SDA", "Sidoarjo", 2);
        Stasiun bg  = new Stasiun("BG",  "Bangil", 2);
        Stasiun ml  = new Stasiun("ML",  "Malang", 3);

        // Daop 9 Jember
        Stasiun pb  = new Stasiun("PB",  "Probolinggo", 2);
        Stasiun kk  = new Stasiun("KK",  "Klakah", 1);
        Stasiun lm  = new Stasiun("LM",  "Lumajang", 2);
        Stasiun jr  = new Stasiun("JR",  "Jember", 3);
        Stasiun klt = new Stasiun("KLT", "Kalisat", 1);
        Stasiun bo  = new Stasiun("BO",  "Bondowoso", 2);
        Stasiun bwi = new Stasiun("BWI", "Banyuwangi Kota", 2);
        Stasiun ktg = new Stasiun("KTG", "Ketapang", 2);

        Stasiun[] stasiunJatim = {
            mn, po, kts, kd, bl,
            bj, sbi, sb, sgu, wo, mr, sda, bg, ml,
            pb, kk, lm, jr, klt, bo, bwi, ktg
        };
        for (Stasiun s : stasiunJatim) {
            jaringanRel.tambahStasiun(s);
        }

        // 2A. Bangun Jalur Rel Awal Berstatus AKTIF
        // Koridor Utara Jatim
        jaringanRel.bangunRelDuaArah("BJ",  "SBI", 89, 45000);
        jaringanRel.bangunRelDuaArah("SBI", "SB",  20, 10000);
        jaringanRel.bangunRelDuaArah("SB",  "SGU", 9, 10000);

        // Koridor Barat & Tengah Jatim
        jaringanRel.bangunRelDuaArah("MN",  "KTS", 62, 35000);
        jaringanRel.bangunRelDuaArah("KTS", "MR",  37, 20000);
        jaringanRel.bangunRelDuaArah("MR",  "WO",  31, 20000);
        jaringanRel.bangunRelDuaArah("WO",  "SGU", 8, 10000);

        // Cabang Selatan Kertosono & Koridor Malang
        jaringanRel.bangunRelDuaArah("KTS", "KD",  37, 15000);
        jaringanRel.bangunRelDuaArah("KD",  "BL",  88, 25000);
        jaringanRel.bangunRelDuaArah("WO",  "SDA", 25, 12000);
        jaringanRel.bangunRelDuaArah("SDA", "BG",  28, 15000);
        jaringanRel.bangunRelDuaArah("BG",  "ML",  72, 30000);
        jaringanRel.bangunRelDuaArah("ML",  "BL",  140, 40000);

        // Koridor Timur / Tapal Kuda
        jaringanRel.bangunRelDuaArah("BG",  "PB",  59, 25000);
        jaringanRel.bangunRelDuaArah("PB",  "KK",  30, 20000);
        jaringanRel.bangunRelDuaArah("KK",  "JR",  76, 35000);
        jaringanRel.bangunRelDuaArah("JR",  "KLT", 20, 12000);
        jaringanRel.bangunRelDuaArah("KLT", "BWI", 109, 50000);
        jaringanRel.bangunRelDuaArah("BWI", "KTG", 14, 10000);

        // 2B. Daftarkan 3 Jalur Rel Berstatus NON-AKTIF (Bisa diaktifkan kembali oleh pemain)
        jaringanRel.tambahRelNonAktifDuaArah("MN",  "PO", 45, 25000); // Madiun - Ponorogo
        jaringanRel.tambahRelNonAktifDuaArah("KK",  "LM", 30, 15000); // Klakah - Lumajang
        jaringanRel.tambahRelNonAktifDuaArah("KLT", "BO", 35, 20000); // Kalisat - Bondowoso

        // 3. Armada Kereta Awal
        Kereta ka1 = new KeretaKomuter("KA-01", "Commuter Line Penataran - Dhoho");
        Kereta ka2 = new KeretaEkspres("KA-02", "Arjuno");
        Kereta ka3 = new KeretaEkspres("KA-03", "Ijen Ekspres");
        armadaKereta.add(ka1);
        armadaKereta.add(ka2);
        armadaKereta.add(ka3);

        // 4. Jadwal Awal (Otomatis terurut oleh Insertion Sort)
        manajemenStasiun.tambahJadwal(new JadwalKereta(ka2, sgu, ml, 420)); // 07:00 SGU -> KTG
        manajemenStasiun.tambahJadwal(new JadwalKereta(ka1, sgu, bl,  360)); // 06:00 SGU -> BL
        manajemenStasiun.tambahJadwal(new JadwalKereta(ka3, ml,  ktg, 510)); // 08:30 MN  -> SGU
    }

    private List<PermintaanPenumpang> bangkitkanPermintaanHarian() {
        // Hanya mengambil stasiun yang sudah terhubung minimal 1 jalur rel AKTIF
        List<Stasiun> stasiunTerjangkau = new ArrayList<>();
        for (Stasiun s : jaringanRel.getSemuaStasiun()) {
            if (jaringanRel.punyaRelAktif(s)) {
                stasiunTerjangkau.add(s);
            }
        }

        List<PermintaanPenumpang> daftar = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Stasiun asal = stasiunTerjangkau.get(random.nextInt(stasiunTerjangkau.size()));
            Stasiun tujuan;
            do {
                tujuan = stasiunTerjangkau.get(random.nextInt(stasiunTerjangkau.size()));
            } while (tujuan.equals(asal));

            int penumpang = 45 + random.nextInt(76); // 45 - 120 penumpang
            boolean inginTercepat = (i != 1); // Campuran Dijkstra & BFS
            daftar.add(new PermintaanPenumpang(asal, tujuan, penumpang, inginTercepat));
        }
        return daftar;
    }

    public void jalankanGame() {
        Scanner sc = new Scanner(System.in);
        System.out.println(BIRU + "=================================================================" + RESET);
        System.out.println(BIRU + "   METRO TYCOON: SIMULASI JARINGAN KERETA API JAWA TIMUR        " + RESET);
        System.out.printf("   Target: Capai Modal Rp%,.0f & Reputasi >= 50%% dalam %d Hari!%n", targetModal, maxHari);
        System.out.println(BIRU + "=================================================================" + RESET);

        while (hari <= maxHari && modal > 0 && reputasi >= 30) {
            List<PermintaanPenumpang> permintaanHariIni = bangkitkanPermintaanHarian();
            boolean hariSelesai = false;

            while (!hariSelesai) {
                tampilkanDashboard(permintaanHariIni);
                System.out.println("\n[MENU AKSI MANAJER]");
                System.out.println("1. Lihat Peta Graf & Daftar Rel (Aktif & Non-Aktif)");
                System.out.println("2. Bangun Jalur Rel Baru Bebas Antar-Stasiun (Biaya: Rp 1.500.000)");
                System.out.println("3. Reaktivasi Jalur Rel Non-Aktif (Biaya: Rp 800.000)");
                System.out.println("4. Beli Armada Kereta Baru");
                System.out.println("5. Tambah & Lihat Papan Jadwal (Insertion Sort)");
                System.out.println("6. Uji Perbandingan Rute (Dijkstra vs BFS)");
                System.out.println("7. Perluas Kapasitas Peron Stasiun (Biaya: Rp 1.000.000)");
                System.out.println("8. Jalankan Operasional & Akhiri Hari Ini ->");
                System.out.println("0. Keluar Permainan");
                System.out.print("Pilih menu (0-8): ");

                int pilihan = bacaAngka(sc);
                switch (pilihan) {
                    case 1:
                        jaringanRel.tampilkanPetaVisual();
                        jaringanRel.tampilkanPeta();
                        break;
                    case 2:
                        menuBangunRel(sc);
                        break;
                    case 3:
                        menuReaktivasiRel(sc);
                        break;
                    case 4:
                        menuBeliKereta(sc);
                        break;
                    case 5:
                        menuJadwal(sc);
                        break;
                    case 6:
                        menuCekRute(sc);
                        break;
                    case 7:
                        menuPerluasPeron(sc);
                        break;
                    case 8:
                        eksekusiAkhirHari(permintaanHariIni);
                        hariSelesai = true;
                        hari++;
                        break;
                    case 0:
                        System.out.println("Permainan dihentikan. Terima kasih telah bermain!");
                        sc.close();
                        return;
                    default:
                        System.out.println(MERAH + "Pilihan tidak valid!" + RESET);
                }
            }
        }

        tampilkanHasilAkhir();
        sc.close();
    }

    private void tampilkanDashboard(List<PermintaanPenumpang> permintaan) {
        System.out.println("\n=================================================================");
        System.out.printf("  HARI KE-%d/%d | MODAL: %sRp%,.0f%s | REPUTASI: %s%d%%%s | ARMADA: %d KA%n",
                hari, maxHari, HIJAU, modal, RESET, KUNING, reputasi, RESET, armadaKereta.size());
        System.out.println("=================================================================");
        System.out.println("[PERMINTAAN PENUMPANG HARI INI]");
        for (int i = 0; i < permintaan.size(); i++) {
            PermintaanPenumpang p = permintaan.get(i);
            String pref = p.inginTercepat ? "Rute Tercepat (Dijkstra)" : "Minim Transit (BFS)";
            System.out.printf("  %d. %d Penumpang: %s -> %s | Preferensi: %s%n",
                    i + 1, p.jumlahPenumpang, p.asal, p.tujuan, pref);
        }
    }

    private void menuBangunRel(Scanner sc) {
        double biaya = 1_500_000;
        if (modal < biaya) {
            System.out.println(MERAH + "Modal tidak mencukupi untuk membangun rel baru!" + RESET);
            return;
        }
        jaringanRel.tampilkanPetaVisual();
        System.out.println("Pemain bebas menghubungkan 2 stasiun mana saja (misal KTG -> BO atau BL -> ML).");
        System.out.print("Masukkan Kode Stasiun Asal: ");
        String kodeAsal = sc.nextLine().trim().toUpperCase();
        System.out.print("Masukkan Kode Stasiun Tujuan: ");
        String kodeTujuan = sc.nextLine().trim().toUpperCase();

        Stasiun a = jaringanRel.getStasiun(kodeAsal);
        Stasiun b = jaringanRel.getStasiun(kodeTujuan);

        if (a == null || b == null || a.equals(b)) {
            System.out.println(MERAH + "Gagal! Kode stasiun tidak ditemukan atau sama." + RESET);
            return;
        }

        JalurRel relAda = jaringanRel.getRel(a, b);
        if (relAda != null) {
            if (!relAda.isAktif()) {
                System.out.println(KUNING + "Jalur " + kodeAsal + " <-> " + kodeTujuan +
                        " berstatus NON-AKTIF. Gunakan Menu 3 untuk mereaktivasinya (Rp 800.000)!" + RESET);
            } else {
                System.out.println(MERAH + "Jalur " + kodeAsal + " <-> " + kodeTujuan + " sudah aktif!" + RESET);
            }
            return;
        }

        int waktu = 35 + random.nextInt(31); // 35 - 65 menit
        double tarif = 25000;
        if (jaringanRel.bangunRelDuaArah(kodeAsal, kodeTujuan, waktu, tarif)) {
            modal -= biaya;
            System.out.printf(HIJAU + "Berhasil membangun jalur baru %s <-> %s (%d mnt | Rp%,.0f)!%n" + RESET,
                    kodeAsal, kodeTujuan, waktu, tarif);
        }
    }

    private void menuReaktivasiRel(Scanner sc) {
        double biayaReaktivasi = 800_000;
        if (!jaringanRel.adaJalurNonAktif()) {
            System.out.println(HIJAU + "Semua jalur rel non-aktif sudah berhasil diaktifkan!" + RESET);
            return;
        }
        if (modal < biayaReaktivasi) {
            System.out.println(MERAH + "Modal tidak mencukupi (Butuh Rp 800.000)!" + RESET);
            return;
        }

        jaringanRel.tampilkanDaftarRelNonAktif();
        System.out.print("Masukkan Kode Stasiun 1 (misal MN / KK / KLT): ");
        String kodeA = sc.nextLine().trim().toUpperCase();
        System.out.print("Masukkan Kode Stasiun 2 (misal PO / LM / BO): ");
        String kodeB = sc.nextLine().trim().toUpperCase();

        if (jaringanRel.aktifkanRelDuaArah(kodeA, kodeB)) {
            modal -= biayaReaktivasi;
            System.out.printf(HIJAU + "Reaktivasi berhasil! Jalur %s <-> %s kini AKTIF dan siap dilalui kereta!%n" + RESET,
                    kodeA, kodeB);
        } else {
            System.out.println(MERAH + "Gagal! Pastikan pasangan stasiun memiliki jalur berstatus NON-AKTIF." + RESET);
        }
    }

    private void menuBeliKereta(Scanner sc) {
        System.out.println("\n[PILIH JENIS ARMADA KERETA]");
        System.out.println("1. Kereta Komuter / Lokal (Kapasitas 150 | Tarif Standar) - Rp 1.500.000");
        System.out.println("2. Kereta Ekspres Antarkota (Kapasitas 80 | 30% Lebih Cepat, Tarif 1.5x) - Rp 2.500.000");
        System.out.print("Pilihan: ");
        int jenis = bacaAngka(sc);

        double harga = (jenis == 2) ? 2_500_000 : 1_500_000;
        if (modal < harga) {
            System.out.println(MERAH + "Modal tidak mencukupi!" + RESET);
            return;
        }
        System.out.print("Masukkan Nama Kereta Baru (misal Jayabaya / Penataran): ");
        String nama = sc.nextLine().trim();
        String id = String.format("KA-%02d", armadaKereta.size() + 1);

        Kereta baru = (jenis == 2) ? new KeretaEkspres(id, nama) : new KeretaKomuter(id, nama);
        armadaKereta.add(baru);
        modal -= harga;
        System.out.println(HIJAU + "Armada baru berhasil dibeli: " + baru + RESET);
    }

    private void menuJadwal(Scanner sc) {
        manajemenStasiun.tampilkanPapanJadwal();
        System.out.print("\nTambah jadwal baru? (y/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("y")) return;

        System.out.println("Daftar Armada:");
        for (int i = 0; i < armadaKereta.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + armadaKereta.get(i));
        }
        System.out.print("Pilih nomor kereta: ");
        int idx = bacaAngka(sc) - 1;
        if (idx < 0 || idx >= armadaKereta.size()) {
            System.out.println(MERAH + "Nomor kereta tidak valid." + RESET);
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

        if (asal == null || tujuan == null || asal.equals(tujuan)) {
            System.out.println(MERAH + "Stasiun asal/tujuan tidak valid." + RESET);
            return;
        }

        manajemenStasiun.tambahJadwal(new JadwalKereta(armadaKereta.get(idx), asal, tujuan, (jam * 60) + menit));
        System.out.println(HIJAU + "Jadwal ditambahkan & diurutkan otomatis dengan Insertion Sort!" + RESET);
        manajemenStasiun.tampilkanPapanJadwal();
    }

    private void menuCekRute(Scanner sc) {
        jaringanRel.tampilkanPetaVisual();
        System.out.print("Kode Stasiun Asal: ");
        Stasiun asal = jaringanRel.getStasiun(sc.nextLine().trim());
        System.out.print("Kode Stasiun Tujuan: ");
        Stasiun tujuan = jaringanRel.getStasiun(sc.nextLine().trim());

        if (asal == null || tujuan == null) {
            System.out.println(MERAH + "Kode stasiun tidak ditemukan." + RESET);
            return;
        }

        HasilRute ruteTercepat = pathFinder.cariRuteDijkstra(jaringanRel, asal, tujuan, true);
        HasilRute ruteMinTransit = pathFinder.cariRuteBFS(jaringanRel, asal, tujuan);

        System.out.println("\n--- HASIL ANALISIS ALGORITMA RUTE (JAWA TIMUR) ---");
        if (ruteTercepat == null || ruteMinTransit == null) {
            System.out.println(KUNING + "Rute belum tersedia! Pastikan jalur rel menuju stasiun tersebut sudah aktif/dibangun." + RESET);
            return;
        }

        System.out.printf("1. [Dijkstra - Tercepat] : %s | Waktu: %d mnt | Tarif: Rp%,.0f | Transit: %d%n",
                ruteTercepat.formatJalur(), ruteTercepat.getTotalWaktu(),
                ruteTercepat.getTotalTarif(), ruteTercepat.getJumlahTransit());
        System.out.printf("2. [BFS - Minim Transit] : %s | Waktu: %d mnt | Tarif: Rp%,.0f | Transit: %d%n",
                ruteMinTransit.formatJalur(), ruteMinTransit.getTotalWaktu(),
                ruteMinTransit.getTotalTarif(), ruteMinTransit.getJumlahTransit());
    }

    private void menuPerluasPeron(Scanner sc) {
        double biayaPeron = 1_000_000;
        System.out.println("\n[DAFTAR KAPASITAS PERON STASIUN JAWA TIMUR]");
        for (Stasiun s : jaringanRel.getSemuaStasiun()) {
            System.out.printf("  %-26s : %d Peron%n", s.toString(), s.getKapasitasPeron());
        }
        System.out.print("Masukkan Kode Stasiun untuk +1 peron (Biaya Rp 1.000.000, atau 0 batal): ");
        String kode = sc.nextLine().trim().toUpperCase();
        if (kode.equals("0")) return;

        Stasiun target = jaringanRel.getStasiun(kode);
        if (target == null) {
            System.out.println(MERAH + "Kode stasiun tidak ditemukan." + RESET);
        } else if (modal < biayaPeron) {
            System.out.println(MERAH + "Modal tidak mencukupi!" + RESET);
        } else {
            target.tambahPeron();
            modal -= biayaPeron;
            System.out.printf(HIJAU + "Berhasil! Stasiun %s kini memiliki %d peron.%n" + RESET,
                    target.getNama(), target.getKapasitasPeron());
        }
    }

    private void eksekusiAkhirHari(List<PermintaanPenumpang> permintaan) {
        System.out.println("\n" + BIRU + ">>> MENJALANKAN SIMULASI OPERASIONAL HARI KE-" + hari + " <<<" + RESET);
        double totalPendapatan = 0;
        Set<Kereta> keretaBeroperasi = new HashSet<>();

        for (Stasiun s : jaringanRel.getSemuaStasiun()) {
            s.resetPeronHarian();
        }

        // TAHAP 1: Eksekusi seluruh perjalanan kereta sesuai Papan Jadwal (Insertion Sort)
        System.out.println("\n[1. OPERASIONAL KERETA TERJADWAL]");
        List<JadwalKereta> daftarJadwal = manajemenStasiun.getPapanJadwal();
        if (daftarJadwal.isEmpty()) {
            System.out.println("  Tidak ada jadwal kereta yang beroperasi hari ini.");
        } else {
            for (JadwalKereta j : daftarJadwal) {
                Kereta ka = j.getKereta();
                keretaBeroperasi.add(ka);

                boolean macetAsal = manajemenStasiun.prosesAntreanPeron(j.getAsal(), ka);
                boolean macetTujuan = manajemenStasiun.prosesAntreanPeron(j.getTujuan(), ka);
                if (macetAsal || macetTujuan) {
                    reputasi -= 2;
                    System.out.println(KUNING + "    [!] Antrean peron padat, reputasi -2%." + RESET);
                }

                HasilRute ruteJadwal = pathFinder.cariRuteDijkstra(jaringanRel, j.getAsal(), j.getTujuan(), true);
                if (ruteJadwal != null) {
                    int waktuAktual = ka.hitungWaktuTempuh(ruteJadwal.getTotalWaktu());
                    int penumpangTerjadwal = (int) (ka.getKapasitasPenumpang() * 0.7);
                    double pendapatanJadwal = penumpangTerjadwal * ka.hitungTarif(ruteJadwal.getTotalTarif());
                    totalPendapatan += pendapatanJadwal;

                    System.out.printf("  * [%s] %s (%s) | Rute: %s (%d mnt) | %d penumpang -> +Rp%,.0f%n",
                            j.getFormatJam(), ka.getId(), ka.getNama(),
                            ruteJadwal.formatJalur(), waktuAktual, penumpangTerjadwal, pendapatanJadwal);
                } else {
                    System.out.printf(MERAH + "  * [%s] %s gagal berangkat: jalur %s -> %s belum aktif/terhubung!%n" + RESET,
                            j.getFormatJam(), ka.getId(), j.getAsal().getKode(), j.getTujuan().getKode());
                }
            }
        }

        // TAHAP 2: Eksekusi Permintaan Penumpang Harian (Dijkstra vs BFS)
        System.out.println("\n[2. LAYANAN PERMINTAAN PENUMPANG HARIAN]");
        for (int i = 0; i < permintaan.size(); i++) {
            PermintaanPenumpang p = permintaan.get(i);
            Kereta kaAktif = armadaKereta.get((hari + i) % armadaKereta.size());
            keretaBeroperasi.add(kaAktif);

            if (manajemenStasiun.prosesAntreanPeron(p.asal, kaAktif)) {
                reputasi -= 2;
                System.out.println(KUNING + "    [!] Peron stasiun asal penuh, reputasi -2%." + RESET);
            }

            HasilRute rute = p.inginTercepat
                    ? pathFinder.cariRuteDijkstra(jaringanRel, p.asal, p.tujuan, true)
                    : pathFinder.cariRuteBFS(jaringanRel, p.asal, p.tujuan);

            if (rute != null) {
                int terangkut = Math.min(p.jumlahPenumpang, kaAktif.getKapasitasPenumpang());
                double tarifPerOrang = kaAktif.hitungTarif(rute.getTotalTarif());
                double pendapatan = terangkut * tarifPerOrang;
                totalPendapatan += pendapatan;

                System.out.printf("  * %s | Rute %s (%s): %d/%d penumpang -> +Rp%,.0f%n",
                        kaAktif.getId(), rute.formatJalur(), p.inginTercepat ? "Dijkstra" : "BFS",
                        terangkut, p.jumlahPenumpang, pendapatan);

                if (rute.getTotalWaktu() > 420) {
                    reputasi -= 5;
                    System.out.println(KUNING + "    [!] Rute memutar terlalu jauh (>420 mnt), reputasi -5%." + RESET);
                } else {
                    reputasi = Math.min(100, reputasi + 3);
                }
            }
        }

        double biayaOperasional = keretaBeroperasi.size() * 250_000;
        double profitBersih = totalPendapatan - biayaOperasional;
        modal += profitBersih;

        System.out.println("\n[RINGKASAN KEUANGAN HARI KE-" + hari + "]");
        System.out.printf("  Total Pendapatan Tiket : +Rp%,.0f%n", totalPendapatan);
        System.out.printf("  Biaya Operasional KA   : -Rp%,.0f (%d armada beroperasi)%n",
                biayaOperasional, keretaBeroperasi.size());
        System.out.printf("  Profit Bersih Hari Ini : %sRp%,.0f%s%n",
                profitBersih >= 0 ? HIJAU : MERAH, profitBersih, RESET);
    }

    private void tampilkanHasilAkhir() {
        System.out.println("\n=================================================================");
        if (modal >= targetModal && reputasi >= 50) {
            System.out.println(HIJAU + "  SELAMAT! ANDA MEMENANGKAN METRO TYCOON JAWA TIMUR!" + RESET);
        } else {
            System.out.println(MERAH + "  GAME OVER! Target perusahaan belum tercapai." + RESET);
        }
        System.out.printf("  Modal Akhir: Rp%,.0f | Reputasi Akhir: %d%%%n", modal, reputasi);
        System.out.println("=================================================================");
    }

    private int bacaAngka(Scanner sc) {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static void main(String[] args) {
        MetroTycoonApp game = new MetroTycoonApp();
        game.jalankanGame();
    }
}