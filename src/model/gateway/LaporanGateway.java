package model.gateway;

import model.ReportTable;
import java.time.LocalDate;

/** Data untuk modul Laporan Riwayat. Rentang tanggal bersifat inklusif. */
public interface LaporanGateway {

    ReportTable riwayatServis(LocalDate dari, LocalDate sampai) throws GatewayException;

    ReportTable riwayatPenjualan(LocalDate dari, LocalDate sampai) throws GatewayException;

    ReportTable pendapatan(LocalDate dari, LocalDate sampai) throws GatewayException;

    ReportTable riwayatStok(LocalDate dari, LocalDate sampai) throws GatewayException;
}
