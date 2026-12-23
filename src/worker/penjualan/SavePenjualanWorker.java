package worker.penjualan;

import api.PenjualanApiClient;
import model.DetailPenjualan;
import model.Penjualan;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.function.Consumer;

public class SavePenjualanWorker extends SwingWorker<Penjualan, Void> {
    private final PenjualanApiClient api;
    private final String idPelanggan;
    private final String metode;
    private final List<DetailPenjualan> items;
    private final Consumer<Penjualan> onSuccess;
    private final Consumer<Exception> onError;

    public SavePenjualanWorker(PenjualanApiClient api, String idPelanggan, String metode,
                               List<DetailPenjualan> items,
                               Consumer<Penjualan> onSuccess, Consumer<Exception> onError) {
        this.api = api;
        this.idPelanggan = idPelanggan;
        this.metode = metode;
        this.items = items;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Penjualan doInBackground() throws Exception {
        return api.simpan(idPelanggan, metode, items);
    }

    @Override
    protected void done() {
        try {
            onSuccess.accept(get());
        } catch (Exception ex) {
            onError.accept(ex);
        }
    }
}
