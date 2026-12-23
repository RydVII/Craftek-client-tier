package worker.pembayaran;

import api.PembayaranApiClient;

import javax.swing.SwingWorker;
import java.util.function.Consumer;

public class DeletePembayaranWorker extends SwingWorker<Void, Void> {
    private final PembayaranApiClient api;
    private final String idPembayaran;
    private final Runnable onSuccess;
    private final Consumer<Exception> onError;

    public DeletePembayaranWorker(PembayaranApiClient api, String idPembayaran,
                                  Runnable onSuccess, Consumer<Exception> onError) {
        this.api = api;
        this.idPembayaran = idPembayaran;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Void doInBackground() throws Exception {
        api.batalkan(idPembayaran);
        return null;
    }

    @Override
    protected void done() {
        try {
            get();
            onSuccess.run();
        } catch (Exception ex) {
            onError.accept(ex);
        }
    }
}
