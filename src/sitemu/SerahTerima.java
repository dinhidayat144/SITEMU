package sitemu;

import java.time.LocalDateTime;

// Dibantu ChatGPT: bentuk catatan serah terima yang nilainya tidak berubah.
public record SerahTerima(String kodeSerahTerima, String kodeBarang,
        String kodeKlaim, LocalDateTime waktuSerah, String namaPetugas) {
}
