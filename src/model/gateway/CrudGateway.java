package model.gateway;

import model.Identifiable;
import java.util.List;

/**
 * Kontrak akses data generik dari client-tier ke application-tier.
 * Controller hanya bergantung pada interface ini, bukan pada cara komunikasinya
 * (memori, HTTP, socket, dsb), sehingga implementasi dapat diganti tanpa mengubah MVC.
 */
public interface CrudGateway<T extends Identifiable> {

    List<T> findAll() throws GatewayException;

    List<T> search(String keyword) throws GatewayException;

    T findById(String id) throws GatewayException;

    /** Menyimpan data baru. ID dibuat oleh server dan dikembalikan pada objek hasil. */
    T create(T entity) throws GatewayException;

    void update(T entity) throws GatewayException;

    void delete(String id) throws GatewayException;
}
