package sitemu;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

// Dibantu ChatGPT: kelompokkan data umum barang dan status penitipannya.
public abstract class BarangTemuan implements DapatDiklaim {
    public enum Status { DITITIPKAN, DIKEMBALIKAN }

    private final String kode;
    private final String nama;
    private final String kategori;
    private final String lokasiPenemuan;
    private final LocalDate tanggalTerima;
    private final LokasiSimpan lokasiSimpan;
    private Status status = Status.DITITIPKAN;

    protected BarangTemuan(String kode, String nama, String kategori,
            String lokasiPenemuan, LocalDate tanggalTerima, LokasiSimpan lokasiSimpan) {
        this.kode = kode.trim().toUpperCase(Locale.ROOT);
        this.nama = nama.trim();
        this.kategori = kategori.trim();
        this.lokasiPenemuan = lokasiPenemuan.trim();
        this.tanggalTerima = Objects.requireNonNull(tanggalTerima);
        this.lokasiSimpan = Objects.requireNonNull(lokasiSimpan);
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public String getLokasiPenemuan() { return lokasiPenemuan; }
    public LocalDate getTanggalTerima() { return tanggalTerima; }
    public LokasiSimpan getLokasiSimpan() { return lokasiSimpan; }
    public Status getStatus() { return status; }

    void tandaiDikembalikan() {
        status = Status.DIKEMBALIKAN;
    }
}
