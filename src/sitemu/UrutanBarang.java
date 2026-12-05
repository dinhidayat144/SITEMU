/*
 * Strategy dipakai karena data titipan yang sama perlu dilihat dalam urutan berbeda.
 * Saat pergantian sif, petugas ingin melihat barang yang paling baru diterima.
 * Saat mahasiswa menyebut nama barang, petugas ingin menelusuri daftar berdasarkan abjad.
 * Memisahkan pembanding membuat kedua pilihan dapat dipakai tanpa mengubah DAO atau data di rak.
 * Dibantu ChatGPT untuk implementasi dan contoh uji; Jobsheet 11 bagian F.
 */
package sitemu;

import java.util.Comparator;

public enum UrutanBarang implements Comparator<BarangTemuan> {
    TERBARU(Comparator.comparing(BarangTemuan::getTanggalTerima).reversed()
            .thenComparing(BarangTemuan::getKode)),
    NAMA(Comparator.comparing(BarangTemuan::getNama, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(BarangTemuan::getKode));

    private final Comparator<BarangTemuan> pembanding;

    UrutanBarang(Comparator<BarangTemuan> pembanding) {
        this.pembanding = pembanding;
    }

    @Override
    public int compare(BarangTemuan kiri, BarangTemuan kanan) {
        return pembanding.compare(kiri, kanan);
    }
}
