import api.LaporanApiClient;
import api.PembayaranApiClient;
import api.PenjualanApiClient;
import api.RealtimeClient;
import com.formdev.flatlaf.FlatLightLaf;
import controller.LaporanController;
import controller.PembayaranServisController;
import controller.PenjualanController;
import view.MainFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            RealtimeClient realtime = new RealtimeClient();
            realtime.connect(frame::setRealtimeStatus);

            new PembayaranServisController(frame.getPembayaranServisPanel(), new PembayaranApiClient(), realtime);
            new PenjualanController(frame.getPenjualanPanel(), new PenjualanApiClient(), realtime);
            new LaporanController(frame.getLaporanPanel(), new LaporanApiClient());

            frame.setVisible(true);
        });
    }
}
