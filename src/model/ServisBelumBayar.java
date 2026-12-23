package model;

public class ServisBelumBayar {
    private String idServis;
    private String idPerangkat;
    private String keluhan;
    private String status;

    public ServisBelumBayar() {}

    public String getIdServis() { return idServis; }
    public String getIdPerangkat() { return idPerangkat; }
    public String getKeluhan() { return keluhan; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        return idServis + " - " + (keluhan != null ? keluhan : "-");
    }
}
