package model.gateway.memory;

import model.gateway.Gateways;

/** Merakit seluruh gateway berbasis memori (mode demo tanpa server). */
public final class MemoryGateways {

    private MemoryGateways() {
    }

    public static Gateways create() {
        return new Gateways(
                new MemoryMasterGateways.Pelanggans(),
                new MemoryMasterGateways.Perangkats(),
                new MemoryMasterGateways.Layanans(),
                new MemoryMasterGateways.Barangs(),
                new MemoryMasterGateways.Suppliers(),
                new MemoryStokMasukGateway(),
                new MemoryMasterGateways.Teknisis(),
                new MemoryServisGateway(),
                new MemoryTransaksiGateways.Pembayarans(),
                new MemoryTransaksiGateways.Penjualans(),
                new MemoryLaporanGateway());
    }
}
