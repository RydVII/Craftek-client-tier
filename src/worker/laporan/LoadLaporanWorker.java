package worker.laporan;

import api.LaporanApiClient;
import model.LaporanResult;

import javax.swing.SwingWorker;
import java.util.function.Consumer;

public class LoadLaporanWorker extends SwingWorker<LaporanResult, Void> {
    private final LaporanApiClient api;
    private final String jenis;
    private final String dari;
    private final String sampai;
    private final Consumer<LaporanResult> onSuccess;
    private final Consumer<Exception> onError;

    public LoadLaporanWorker(LaporanApiClient api, String jenis, String dari, String sampai,
                             Consumer<LaporanResult> onSuccess, Consumer<Exception> onError) {
        this.api = api;
        this.jenis = jenis;
        this.dari = dari;
        this.sampai = sampai;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected LaporanResult doInBackground() throws Exception {
        return api.generate(jenis, dari, sampai);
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
