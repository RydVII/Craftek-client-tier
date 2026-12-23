package api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import model.Pembayaran;
import model.ServisBelumBayar;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class PembayaranApiClient extends BaseApiClient {

    public List<Pembayaran> findAll() throws Exception {
        String json = sendGet("/pembayaran");
        Type listType = new TypeToken<List<Pembayaran>>() {}.getType();
        return gson.fromJson(json, listType);
    }

    public List<ServisBelumBayar> findBelumBayar() throws Exception {
        String json = sendGet("/pembayaran/belum-bayar");
        Type listType = new TypeToken<List<ServisBelumBayar>>() {}.getType();
        return gson.fromJson(json, listType);
    }

    public int getTagihan(String idServis) throws Exception {
        String json = sendGet("/pembayaran/tagihan/" + idServis);
        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
        return obj.get("total").getAsInt();
    }

    public Pembayaran bayar(String idServis, String metode) throws Exception {
        String json = sendPost("/pembayaran", Map.of(
                "idServis", idServis,
                "metode", metode
        ));
        return gson.fromJson(json, Pembayaran.class);
    }

    public void batalkan(String idPembayaran) throws Exception {
        sendDelete("/pembayaran/" + idPembayaran);
    }
}
