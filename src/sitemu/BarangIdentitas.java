package sitemu;

import java.time.LocalDate;

// Dibantu ChatGPT: bedakan petunjuk verifikasi dokumen identitas.
public class BarangIdentitas extends BarangTemuan {
    public BarangIdentitas(String kode, String nama, String lokasiPenemuan,
            LocalDate tanggalTerima, LokasiSimpan lokasiSimpan) {
        super(kode, nama, "Identitas", lokasiPenemuan, tanggalTerima, lokasiSimpan);
    }

    @Override
    public String petunjukVerifikasi() {
        return "Periksa identitas pemilik secara langsung tanpa mempublikasikan data dokumen.";
    }
}
