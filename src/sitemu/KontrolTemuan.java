package sitemu;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Dibantu ChatGPT: kelola koleksi barang, pencarian, klaim, dan aturan serah terima.
public class KontrolTemuan {
    private final Map<String, BarangTemuan> barang = new LinkedHashMap<>();
    private final Map<String, KlaimPengambilan> klaim = new LinkedHashMap<>();
    private final Map<String, SerahTerima> serahTerima = new LinkedHashMap<>();

    public void catatBarang(BarangTemuan temuan) throws SitemuException {
        wajibDiisi(temuan.getKode(), "Kode barang");
        wajibDiisi(temuan.getNama(), "Nama barang");
        if (barang.putIfAbsent(temuan.getKode(), temuan) != null) {
            throw new SitemuException("Kode barang " + temuan.getKode() + " sudah terdaftar.");
        }
    }

    public List<BarangTemuan> cariBarang(String kataKunci) {
        String kata = kataKunci.trim().toLowerCase(Locale.ROOT);
        List<BarangTemuan> hasil = new ArrayList<>();
        for (BarangTemuan item : barang.values()) {
            if (item.getKode().toLowerCase(Locale.ROOT).contains(kata)
                    || item.getNama().toLowerCase(Locale.ROOT).contains(kata)
                    || item.getKategori().toLowerCase(Locale.ROOT).contains(kata)) {
                hasil.add(item);
            }
        }
        return hasil;
    }

    public KlaimPengambilan ajukanKlaim(String kodeBarang, String bukti)
            throws SitemuException {
        BarangTemuan item = ambilBarangTitipan(kodeBarang);
        wajibDiisi(bukti, "Bukti klaim");

        String kode = String.format("KL-%03d", klaim.size() + 1);
        KlaimPengambilan baru = new KlaimPengambilan(kode, item.getKode(), bukti.trim());
        klaim.put(kode, baru);
        return baru;
    }

    public void setujuiKlaim(String kodeKlaim) throws SitemuException {
        KlaimPengambilan pengajuan = ambilKlaim(kodeKlaim);
        ambilBarangTitipan(pengajuan.getKodeBarang());
        pengajuan.setujui();
    }

    public SerahTerima serahkanBarang(String kodeKlaim, String namaPetugas)
            throws SitemuException {
        KlaimPengambilan pengajuan = ambilKlaim(kodeKlaim);
        BarangTemuan item = ambilBarangTitipan(pengajuan.getKodeBarang());
        if (pengajuan.getStatus() != KlaimPengambilan.Status.DISETUJUI) {
            throw new SitemuException("Klaim " + pengajuan.getKode() + " belum disetujui.");
        }
        wajibDiisi(namaPetugas, "Nama petugas");

        String kode = String.format("ST-%03d", serahTerima.size() + 1);
        SerahTerima catatan = new SerahTerima(kode, item.getKode(), pengajuan.getKode(),
                LocalDateTime.now(), namaPetugas.trim());
        serahTerima.put(item.getKode(), catatan);
        item.tandaiDikembalikan();
        return catatan;
    }

    public List<SerahTerima> riwayatSerahTerima() {
        return List.copyOf(serahTerima.values());
    }

    private BarangTemuan ambilBarangTitipan(String kodeBarang) throws SitemuException {
        BarangTemuan item = barang.get(kodeBarang.trim().toUpperCase(Locale.ROOT));
        if (item == null) {
            throw new SitemuException("Barang " + kodeBarang + " tidak ditemukan.");
        }
        if (item.getStatus() == BarangTemuan.Status.DIKEMBALIKAN) {
            throw new SitemuException("Barang " + item.getKode() + " sudah dikembalikan.");
        }
        return item;
    }

    private KlaimPengambilan ambilKlaim(String kodeKlaim) throws SitemuException {
        KlaimPengambilan pengajuan = klaim.get(kodeKlaim.trim().toUpperCase(Locale.ROOT));
        if (pengajuan == null) {
            throw new SitemuException("Klaim " + kodeKlaim + " tidak ditemukan.");
        }
        return pengajuan;
    }

    private void wajibDiisi(String nilai, String namaIsian) throws SitemuException {
        if (nilai == null || nilai.isBlank()) {
            throw new SitemuException(namaIsian + " tidak boleh kosong.");
        }
    }
}
