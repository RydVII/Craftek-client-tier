package worker.pembayaran;

import api.PembayaranApiClient;
import model.Pembayaran;
import model.ServisBelumBayar;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.function.Consumer;

public class LoadPembayaranWorker extends SwingWorker<LoadPembayaranWorker.Result, Void> {
    public record Result(List<Pembayaran> pembayaranList, List<ServisBelumBayar> belumBayarList) {}

    private final PembayaranApiClient api;
    private final Consumer<Result> onSuccess;
    private final Consumer<Exception> onError;

    public LoadPembayaranWorker(PembayaranApiClient api, Consumer<Result> onSuccess, Consumer<Exception> onError) {
        this.api = api;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Result doInBackground() throws Exception {
        return new Result(api.findAll(), api.findBelumBayar());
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
