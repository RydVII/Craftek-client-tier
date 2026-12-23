package api;

import model.LaporanResult;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class LaporanApiClient extends BaseApiClient {

    public LaporanResult generate(String jenis, String dari, String sampai) throws Exception {
        String qDari = URLEncoder.encode(dari, StandardCharsets.UTF_8);
        String qSampai = URLEncoder.encode(sampai, StandardCharsets.UTF_8);
        String json = sendGet("/laporan/" + jenis.toLowerCase() + "?dari=" + qDari + "&sampai=" + qSampai);
        return gson.fromJson(json, LaporanResult.class);
    }
}
