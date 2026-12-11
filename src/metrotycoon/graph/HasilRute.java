package metrotycoon.graph;

import java.util.List;
import java.util.stream.Collectors;
import metrotycoon.model.Stasiun;

public class HasilRute {
    private List<Stasiun> jalur;
    private int totalWaktu;
    private double totalTarif;

    public HasilRute(List<Stasiun> jalur, int totalWaktu, double totalTarif) {
        this.jalur = jalur;
        this.totalWaktu = totalWaktu;
        this.totalTarif = totalTarif;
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
        return Math.max(0, jalur.size() - 2);
    }

    public String formatJalur() {
        return jalur.stream()
                .map(Stasiun::getKode)
                .collect(Collectors.joining(" -> "));
    }
}