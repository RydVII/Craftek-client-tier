package model.gateway;

import model.Perangkat;
import java.util.List;

public interface PerangkatGateway extends CrudGateway<Perangkat> {
    List<Perangkat> findByPelanggan(String idPelanggan) throws GatewayException;
}
