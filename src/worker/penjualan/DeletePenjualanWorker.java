package worker.penjualan;

import api.PenjualanApiClient;

import javax.swing.SwingWorker;
import java.util.function.Consumer;

public class DeletePenjualanWorker extends SwingWorker<Void, Void> {
    private final PenjualanApiClient api;
    private final String idPenjualan;
    private final Runnable onSuccess;
    private final Consumer<Exception> onError;

    public DeletePenjualanWorker(PenjualanApiClient api, String idPenjualan,
                                 Runnable onSuccess, Consumer<Exception> onError) {
        this.api = api;
        this.idPenjualan = idPenjualan;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Void doInBackground() throws Exception {
        api.batalkan(idPenjualan);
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
