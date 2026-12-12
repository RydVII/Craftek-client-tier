package model.gateway;

import model.MetodeBayar;
import model.Pembayaran;
import model.Servis;
import java.util.List;

public interface PembayaranGateway {

    List<Pembayaran> findAll() throws GatewayException;

    /** Servis berstatus Selesai yang belum memiliki pembayaran. */
    List<Servis> findServisBelumBayar() throws GatewayException;

    long totalTagihan(String idServis) throws GatewayException;

    /** Membayar servis; status servis otomatis menjadi Diambil. */
    Pembayaran bayar(String idServis, MetodeBayar metode) throws GatewayException;

    /** Membatalkan pembayaran; status servis kembali menjadi Selesai. */
    void batalkan(String idPembayaran) throws GatewayException;
}
