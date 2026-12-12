package util;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/**
 * Pembungkus {@link SwingWorker} supaya proses berat (akses data) berjalan di
 * background thread dan UI (Event Dispatch Thread) tidak freeze.
 *
 * <pre>
 *   AsyncTask.run(view, () -> gateway.findAll(),
 *                 rows -> model.setRows(rows),     // dijalankan di EDT
 *                 ex   -> view.showError(...));    // dijalankan di EDT
 * </pre>
 */
public final class AsyncTask {

    private AsyncTask() {
    }

    /** Menjalankan {@code job} di background lalu mengirim hasilnya ke {@code onSuccess} di EDT. */
    public static <R> void run(BusyAware ui, Callable<R> job, Consumer<R> onSuccess, Consumer<Exception> onError) {
        if (ui != null) {
            ui.setBusy(true);
        }
        new SwingWorker<R, Void>() {
            @Override
            protected R doInBackground() throws Exception {
                return job.call();
            }

            @Override
            protected void done() {
                try {
                    R result = get();
                    if (ui != null) {
                        ui.setBusy(false);
                    }
                    if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    if (ui != null) {
                        ui.setBusy(false);
                    }
                } catch (ExecutionException e) {
                    if (ui != null) {
                        ui.setBusy(false);
                    }
                    Throwable cause = e.getCause();
                    if (onError != null) {
                        onError.accept(cause instanceof Exception ? (Exception) cause : new Exception(cause));
                    }
                }
            }
        }.execute();
    }

    /** Versi tanpa nilai kembalian (void). */
    public static void runVoid(BusyAware ui, ThrowingRunnable job, Runnable onSuccess, Consumer<Exception> onError) {
        run(ui, () -> {
            job.run();
            return Boolean.TRUE;
        }, ok -> {
            if (onSuccess != null) {
                onSuccess.run();
            }
        }, onError);
    }
}
