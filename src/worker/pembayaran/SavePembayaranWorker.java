package worker.pembayaran;

import api.PembayaranApiClient;
import model.Pembayaran;

import javax.swing.SwingWorker;
import java.util.function.Consumer;

public class SavePembayaranWorker extends SwingWorker<Pembayaran, Void> {
    private final PembayaranApiClient api;
    private final String idServis;
    private final String metode;
    private final Consumer<Pembayaran> onSuccess;
    private final Consumer<Exception> onError;

    public SavePembayaranWorker(PembayaranApiClient api, String idServis, String metode,
                                Consumer<Pembayaran> onSuccess, Consumer<Exception> onError) {
        this.api = api;
        this.idServis = idServis;
        this.metode = metode;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Pembayaran doInBackground() throws Exception {
        return api.bayar(idServis, metode);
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
