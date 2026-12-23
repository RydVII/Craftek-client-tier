package worker.penjualan;

import api.PenjualanApiClient;
import model.BarangOption;
import model.PelangganOption;
import model.Penjualan;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.function.Consumer;

public class LoadPenjualanWorker extends SwingWorker<LoadPenjualanWorker.Result, Void> {
    public record Result(
            List<Penjualan> penjualanList,
            List<BarangOption> barangList,
            List<PelangganOption> pelangganList
    ) {}

    private final PenjualanApiClient api;
    private final Consumer<Result> onSuccess;
    private final Consumer<Exception> onError;

    public LoadPenjualanWorker(PenjualanApiClient api, Consumer<Result> onSuccess, Consumer<Exception> onError) {
        this.api = api;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected Result doInBackground() throws Exception {
        return new Result(api.findAll(), api.findBarangOptions(), api.findPelangganOptions());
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
