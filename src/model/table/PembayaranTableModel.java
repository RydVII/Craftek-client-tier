package model.table;

import model.Pembayaran;
import util.Money;
import java.time.LocalDate;

public class PembayaranTableModel extends ListTableModel<Pembayaran> {
    public PembayaranTableModel() {
        addColumn("ID", String.class, Pembayaran::getIdPembayaran, 80);
        addColumn("Servis", String.class, Pembayaran::getIdServis, 80);
        addColumn("Tanggal Bayar", LocalDate.class, Pembayaran::getTanggalBayar, 100);
        addColumn("Metode", String.class, p -> p.getMetode().getLabel(), 90);
        addColumn("Total", Money.class, p -> Money.of(p.getTotal()), 120);
    }
}
