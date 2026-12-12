package controller;

import model.gateway.BarangGateway;
import model.gateway.StokMasukGateway;
import model.gateway.SupplierGateway;
import model.Barang;
import model.StokMasuk;
import model.Supplier;
import model.table.StokMasukTableModel;
import util.Lookups;
import util.ValidationException;
import util.Validator;
import view.page.StokMasukPanel;
import java.util.List;

/** Controller sub-modul Stok Masuk (memuat supplier dan barang untuk combo box). */
public class StokMasukController extends CrudController<StokMasuk, StokMasukPanel> {

    private final SupplierGateway supplierGateway;
    private final BarangGateway barangGateway;
    private final StokMasukTableModel tableModel;
    private List<Supplier> supplier = List.of();
    private List<Barang> barang = List.of();

    public StokMasukController(StokMasukPanel view, StokMasukGateway gateway, SupplierGateway supplierGateway,
                               BarangGateway barangGateway) {
        this(view, gateway, supplierGateway, barangGateway, new StokMasukTableModel());
    }

    private StokMasukController(StokMasukPanel view, StokMasukGateway gateway, SupplierGateway supplierGateway,
                                BarangGateway barangGateway, StokMasukTableModel tableModel) {
        super(view, gateway, tableModel, "Stok masuk");
        this.supplierGateway = supplierGateway;
        this.barangGateway = barangGateway;
        this.tableModel = tableModel;
    }

    @Override
    protected void fetchLookups() throws Exception {
        supplier = supplierGateway.findAll();
        barang = barangGateway.findAll();
    }

    @Override
    protected void applyLookups() {
        view.setSupplierOptions(supplier);
        view.setBarangOptions(barang);
        tableModel.setLookups(Lookups.names(supplier), Lookups.names(barang));
    }

    @Override
    protected StokMasuk buildEntity(StokMasuk selected) throws ValidationException {
        Supplier sup = Validator.selected("Supplier", view.getSupplier());
        Barang brg = Validator.selected("Barang", view.getBarang());
        return new StokMasuk(idOf(selected), sup.getIdSupplier(), brg.getIdBarang(),
                Validator.date("Tanggal", view.getTanggal(), true),
                Validator.integer("Jumlah", view.getJumlah(), 1),
                Validator.integer("Harga beli", view.getHargaBeli(), 0));
    }
}
