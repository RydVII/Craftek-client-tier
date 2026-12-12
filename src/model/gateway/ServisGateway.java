package model.gateway;

import model.DetailServis;
import model.Servis;
import model.StatusServis;
import java.util.List;

public interface ServisGateway extends CrudGateway<Servis> {

    /** @param status null berarti semua status. */
    List<Servis> findByStatus(StatusServis status) throws GatewayException;

    List<DetailServis> detailOf(String idServis) throws GatewayException;

    /** Menambah layanan (+ suku cadang opsional). Subtotal dihitung server; stok barang berkurang. */
    DetailServis addDetail(DetailServis detail) throws GatewayException;

    /** Menghapus detail; stok barang dikembalikan. */
    void deleteDetail(String idDetail) throws GatewayException;

    /** Mengubah status satu tahap ke depan (Menunggu -> Dikerjakan -> Selesai). */
    void updateStatus(String idServis, StatusServis status) throws GatewayException;

    long totalBiaya(String idServis) throws GatewayException;
}
