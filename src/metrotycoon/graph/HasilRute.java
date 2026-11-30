package metrotycoon.graph;

import java.util.List;
import metrotycoon.model.Stasiun;

public class HasilRute {
    private List<Stasiun> jalur;
    private int totalWaktu;
    private double totalTarif;
    private int jumlahTransit;

    public HasilRute(List<Stasiun> jalur, int totalWaktu, double totalTarif) {
        this.jalur = jalur;
        this.totalWaktu = totalWaktu;
        this.totalTarif = totalTarif;
        this.jumlahTransit = Math.max(0, jalur.size() - 2);
    }

    public List<Stasiun> getJalur() {
        return jalur;
    }

    public int getTotalWaktu() {
        return totalWaktu;
    }

    public double getTotalTarif() {
        return totalTarif;
    }

    public int getJumlahTransit() {
        return jumlahTransit;
    }

    public String formatJalur() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < jalur.size(); i++) {
            sb.append(jalur.get(i).getKode());
            if (i < jalur.size() - 1) {
                sb.append(" -> ");
            }
        }
        return sb.toString();
    }
}
