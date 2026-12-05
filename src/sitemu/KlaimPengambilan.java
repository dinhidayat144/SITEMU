package sitemu;

// Dibantu ChatGPT: simpan bukti klaim dan catat persetujuannya.
public class KlaimPengambilan {
    public enum Status { MENUNGGU, DISETUJUI }

    private final String kode;
    private final String kodeBarang;
    private final String buktiKlaim;
    private Status status = Status.MENUNGGU;

    KlaimPengambilan(String kode, String kodeBarang, String buktiKlaim) {
        this.kode = kode;
        this.kodeBarang = kodeBarang;
        this.buktiKlaim = buktiKlaim;
    }

    public String getKode() { return kode; }
    public String getKodeBarang() { return kodeBarang; }
    public String getBuktiKlaim() { return buktiKlaim; }
    public Status getStatus() { return status; }

    void setujui() {
        status = Status.DISETUJUI;
    }
}
