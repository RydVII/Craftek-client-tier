package api;

import com.google.gson.reflect.TypeToken;
import model.BarangOption;
import model.DetailPenjualan;
import model.PelangganOption;
import model.Penjualan;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PenjualanApiClient extends BaseApiClient {

    public List<Penjualan> findAll() throws Exception {
        String json = sendGet("/penjualan");
        Type listType = new TypeToken<List<Penjualan>>() {}.getType();
        return gson.fromJson(json, listType);
    }

    public List<DetailPenjualan> findDetail(String idPenjualan) throws Exception {
        String json = sendGet("/penjualan/" + idPenjualan + "/detail");
        Type listType = new TypeToken<List<DetailPenjualan>>() {}.getType();
        return gson.fromJson(json, listType);
    }

    public Penjualan simpan(String idPelanggan, String metode, List<DetailPenjualan> items) throws Exception {
        Map<String, Object> penjualanMap = new HashMap<>();
        if (idPelanggan != null && !idPelanggan.isBlank()) {
            penjualanMap.put("idPelanggan", idPelanggan);
        }
        penjualanMap.put("metode", metode);

        List<Map<String, Object>> itemList = new ArrayList<>();
        for (DetailPenjualan d : items) {
            itemList.add(Map.of("idBarang", d.getIdBarang(), "jumlah", d.getJumlah()));
        }

        Map<String, Object> payload = Map.of(
                "penjualan", penjualanMap,
                "items", itemList
        );
        String json = sendPost("/penjualan", payload);
        return gson.fromJson(json, Penjualan.class);
    }

    public void batalkan(String idPenjualan) throws Exception {
        sendDelete("/penjualan/" + idPenjualan);
    }

    public List<BarangOption> findBarangOptions() throws Exception {
        String json = sendGet("/barang");
        Type listType = new TypeToken<List<BarangOption>>() {}.getType();
        return gson.fromJson(json, listType);
    }

    public List<PelangganOption> findPelangganOptions() throws Exception {
        String json = sendGet("/pelanggan");
        Type listType = new TypeToken<List<PelangganOption>>() {}.getType();
        return gson.fromJson(json, listType);
    }
}
