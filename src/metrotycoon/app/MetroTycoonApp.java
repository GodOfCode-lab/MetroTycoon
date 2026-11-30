package metrotycoon.app;

import java.util.*;
import metrotycoon.graph.HasilRute;
import metrotycoon.graph.JaringanRel;
import metrotycoon.graph.PathFinder;
import metrotycoon.model.*;
import metrotycoon.service.ManajemenStasiun;

public class MetroTycoonApp {
    // Kode warna ANSI untuk memperjelas tampilan terminal VSCode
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
    private double modal = 5_000_000;
    private final double targetModal = 12_000_000;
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
        // 1. Buat 5 stasiun awal
        Stasiun stA = new Stasiun("ST-A", "Sentral", 2);
        Stasiun stB = new Stasiun("ST-B", "Utara", 1);
        Stasiun stC = new Stasiun("ST-C", "Timur", 1);
        Stasiun stD = new Stasiun("ST-D", "Selatan", 1);
        Stasiun stE = new Stasiun("ST-E", "Barat", 1);

        jaringanRel.tambahStasiun(stA);
        jaringanRel.tambahStasiun(stB);
        jaringanRel.tambahStasiun(stC);
        jaringanRel.tambahStasiun(stD);
        jaringanRel.tambahStasiun(stE);

        // 2. Bangun jalur rel awal (sengaja dibuat memutar agar pemain bisa bangun jalan pintas)
        jaringanRel.bangunRelDuaArah("ST-A", "ST-B", 15, 5000);
        jaringanRel.bangunRelDuaArah("ST-B", "ST-C", 20, 7000);
        jaringanRel.bangunRelDuaArah("ST-A", "ST-D", 25, 8000);
        jaringanRel.bangunRelDuaArah("ST-C", "ST-E", 30, 10000);

        // 3. Tambah armada kereta awal (Polymorphism: KeretaKomuter & KeretaEkspres)
        Kereta ka1 = new KeretaKomuter("KA-01", "Argo Komuter");
        Kereta ka2 = new KeretaEkspres("KA-02", "Kilat Nusantara");
        armadaKereta.add(ka1);
        armadaKereta.add(ka2);

        // 4. Tambah jadwal awal (otomatis terurut oleh Insertion Sort)
        manajemenStasiun.tambahJadwal(new JadwalKereta(ka2, stA, stC, 540)); // 09:00
        manajemenStasiun.tambahJadwal(new JadwalKereta(ka1, stA, stB, 450)); // 07:30
    }

    private List<PermintaanPenumpang> bangkitkanPermintaanHarian() {
        List<Stasiun> list = new ArrayList<>(jaringanRel.getSemuaStasiun());
        List<PermintaanPenumpang> daftar = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            Stasiun asal = list.get(random.nextInt(list.size()));
            Stasiun tujuan;
            do {
                tujuan = list.get(random.nextInt(list.size()));
            } while (tujuan.equals(asal));

            int penumpang = 40 + random.nextInt(61); // 40 - 100 penumpang
            boolean inginTercepat = (i == 0); // 1 permintaan Dijkstra, 1 permintaan BFS
            daftar.add(new PermintaanPenumpang(asal, tujuan, penumpang, inginTercepat));
        }
        return daftar;
    }

    public void jalankanGame() {
        Scanner sc = new Scanner(System.in);
        System.out.println(BIRU + "=================================================================" + RESET);
        System.out.println(BIRU + "   SELAMAT DATANG DI METRO TYCOON (SIMULASI JARINGAN KERETA)     " + RESET);
        System.out.printf("   Target: Capai Modal Rp%,.0f & Reputasi >= 50%% dalam %d Hari!%n", targetModal, maxHari);
        System.out.println(BIRU + "=================================================================" + RESET);

        while (hari <= maxHari && modal > 0 && reputasi >= 30) {
            List<PermintaanPenumpang> permintaanHariIni = bangkitkanPermintaanHarian();
            boolean hariSelesai = false;

            while (!hariSelesai) {
                tampilkanDashboard(permintaanHariIni);
                System.out.println("\n[MENU AKSI MANAJER]");
                System.out.println("1. Lihat Peta Jaringan Rel");
                System.out.println("2. Bangun Jalur Rel Baru (Biaya: Rp 1.500.000)");
                System.out.println("3. Beli Armada Kereta Baru");
                System.out.println("4. Tambah & Lihat Papan Jadwal (Insertion Sort)");
                System.out.println("5. Uji Perbandingan Rute (Dijkstra vs BFS)");
                System.out.println("6. Jalankan Operasional & Akhiri Hari Ini ->");
                System.out.println("0. Keluar Permainan");
                System.out.print("Pilih menu (0-6): ");

                int pilihan = bacaAngka(sc);
                switch (pilihan) {
                    case 1:
                        jaringanRel.tampilkanPeta();
                        break;
                    case 2:
                        menuBangunRel(sc);
                        break;
                    case 3:
                        menuBeliKereta(sc);
                        break;
                    case 4:
                        menuJadwal(sc);
                        break;
                    case 5:
                        menuCekRute(sc);
                        break;
                    case 6:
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
        jaringanRel.tampilkanPeta();
        System.out.print("Masukkan Kode Stasiun Asal (misal ST-A): ");
        String asal = sc.nextLine().trim().toUpperCase();
        System.out.print("Masukkan Kode Stasiun Tujuan (misal ST-E): ");
        String tujuan = sc.nextLine().trim().toUpperCase();

        int waktu = 10 + random.nextInt(11); // 10 - 20 menit
        double tarif = 6000;
        if (jaringanRel.bangunRelDuaArah(asal, tujuan, waktu, tarif)) {
            modal -= biaya;
            System.out.printf(HIJAU + "Berhasil membangun rel %s <-> %s (%d mnt | Rp%,.0f)!%n" + RESET,
                    asal, tujuan, waktu, tarif);
        } else {
            System.out.println(MERAH + "Gagal! Kode stasiun salah atau jalur sudah terhubung." + RESET);
        }
    }

    private void menuBeliKereta(Scanner sc) {
        System.out.println("\n[PILIH JENIS ARMADA KERETA]");
        System.out.println("1. Kereta Komuter (Kapasitas 150 | Tarif Standar) - Rp 1.500.000");
        System.out.println("2. Kereta Ekspres (Kapasitas 80  | 30% Lebih Cepat, Tarif 1.5x) - Rp 2.500.000");
        System.out.print("Pilihan: ");
        int jenis = bacaAngka(sc);

        double harga = (jenis == 2) ? 2_500_000 : 1_500_000;
        if (modal < harga) {
            System.out.println(MERAH + "Modal tidak mencukupi!" + RESET);
            return;
        }
        System.out.print("Masukkan Nama Kereta Baru: ");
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
        jaringanRel.tampilkanPeta();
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

        System.out.println("\n--- HASIL ANALISIS ALGORITMA RUTE ---");
        if (ruteTercepat != null) {
            System.out.printf("1. [Dijkstra - Tercepat]     : %s | Waktu: %d mnt | Tarif: Rp%,.0f | Transit: %d%n",
                    ruteTercepat.formatJalur(), ruteTercepat.getTotalWaktu(),
                    ruteTercepat.getTotalTarif(), ruteTercepat.getJumlahTransit());
        }
        if (ruteMinTransit != null) {
            System.out.printf("2. [BFS - Minim Transit]     : %s | Waktu: %d mnt | Tarif: Rp%,.0f | Transit: %d%n",
                    ruteMinTransit.formatJalur(), ruteMinTransit.getTotalWaktu(),
                    ruteMinTransit.getTotalTarif(), ruteMinTransit.getJumlahTransit());
        }
    }

    private void eksekusiAkhirHari(List<PermintaanPenumpang> permintaan) {
        System.out.println("\n" + BIRU + ">>> MENJALANKAN SIMULASI OPERASIONAL HARI KE-" + hari + " <<<" + RESET);
        double totalPendapatan = 0;

        // Simulasikan antrean peron stasiun menggunakan Queue
        Kereta kaAktif = armadaKereta.get(hari % armadaKereta.size());
        for (PermintaanPenumpang p : permintaan) {
            manajemenStasiun.prosesAntreanPeron(p.asal, kaAktif);

            HasilRute rute = p.inginTercepat
                    ? pathFinder.cariRuteDijkstra(jaringanRel, p.asal, p.tujuan, true)
                    : pathFinder.cariRuteBFS(jaringanRel, p.asal, p.tujuan);

            if (rute != null) {
                int terangkut = Math.min(p.jumlahPenumpang, kaAktif.getKapasitasPenumpang());
                double tarifPerOrang = kaAktif.hitungTarif(rute.getTotalTarif());
                double pendapatan = terangkut * tarifPerOrang;
                totalPendapatan += pendapatan;

                System.out.printf("  * Rute %s (%s): %d/%d penumpang terangkut -> +Rp%,.0f%n",
                        rute.formatJalur(), p.inginTercepat ? "Dijkstra" : "BFS",
                        terangkut, p.jumlahPenumpang, pendapatan);

                if (rute.getTotalWaktu() > 55) {
                    reputasi -= 5;
                    System.out.println(KUNING + "    [!] Waktu tempuh terlalu lama (>55 mnt), reputasi -5%." + RESET);
                } else {
                    reputasi = Math.min(100, reputasi + 3);
                }
            }
        }

        double biayaOperasional = armadaKereta.size() * 250_000;
        double profitBersih = totalPendapatan - biayaOperasional;
        modal += profitBersih;

        System.out.printf("  Total Pendapatan Tiket : +Rp%,.0f%n", totalPendapatan);
        System.out.printf("  Biaya Operasional KA   : -Rp%,.0f%n", biayaOperasional);
        System.out.printf("  Profit Bersih Hari Ini : %sRp%,.0f%s%n",
                profitBersih >= 0 ? HIJAU : MERAH, profitBersih, RESET);
    }

    private void tampilkanHasilAkhir() {
        System.out.println("\n=================================================================");
        if (modal >= targetModal && reputasi >= 50) {
            System.out.println(HIJAU + "  SELAMAT! ANDA MEMENANGKAN METRO TYCOON!" + RESET);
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
