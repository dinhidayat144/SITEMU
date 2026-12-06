package sitemu;

// Dibantu ChatGPT: gunakan satu aturan validasi teks untuk controller barang dan klaim.
final class ValidasiTeks {
    private ValidasiTeks() {}

    static String wajib(String nilai, String label, int batas) throws SitemuException {
        if (nilai == null || nilai.isBlank())
            throw new SitemuException(label + " wajib diisi.");
        String bersih = nilai.trim();
        if (bersih.length() > batas)
            throw new SitemuException(label + " maksimal " + batas + " karakter.");
        return bersih;
    }
}
