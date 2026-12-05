package sitemu;

// Dibantu ChatGPT: gunakan checked exception untuk kegagalan aturan SITEMU.
public class SitemuException extends Exception {
    private static final long serialVersionUID = 1L;

    public SitemuException(String pesan) {
        super(pesan);
    }
}
