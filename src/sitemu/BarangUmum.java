package sitemu;

import java.time.LocalDate;

// Dibantu ChatGPT: bedakan petunjuk verifikasi barang umum.
public class BarangUmum extends BarangTemuan {
    public BarangUmum(String kode, String nama, String kategori,
            String lokasiPenemuan, LocalDate tanggalTerima, LokasiSimpan lokasiSimpan) {
        super(kode, nama, kategori, lokasiPenemuan, tanggalTerima, lokasiSimpan);
    }

    @Override
    public String petunjukVerifikasi() {
        return "Cocokkan warna, merek, atau ciri khusus barang.";
    }
}
