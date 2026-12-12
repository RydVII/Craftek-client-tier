package model.gateway;

import model.Barang;
import java.util.List;

public interface BarangGateway extends CrudGateway<Barang> {
    /** Barang yang stoknya sudah mencapai / di bawah stok minimum. */
    List<Barang> findStokMenipis() throws GatewayException;
}
