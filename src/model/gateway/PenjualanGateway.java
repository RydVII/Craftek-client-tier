package model.gateway;

import model.DetailPenjualan;
import model.Penjualan;
import java.util.List;

public interface PenjualanGateway {

    List<Penjualan> findAll() throws GatewayException;

    List<DetailPenjualan> detailOf(String idPenjualan) throws GatewayException;

    /** Menyimpan penjualan beserta itemnya. Harga, subtotal, total dihitung server; stok berkurang. */
    Penjualan simpan(Penjualan penjualan, List<DetailPenjualan> items) throws GatewayException;

    /** Membatalkan penjualan; stok barang dikembalikan. */
    void batalkan(String idPenjualan) throws GatewayException;
}
