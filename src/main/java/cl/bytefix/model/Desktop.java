package cl.bytefix.model;

public class Desktop extends Equipo {
    private int wattsFuente;
    private String tipoGabinete;

    public Desktop(String codigoOrden, String marca, String modelo, int anioCompra,
                   EstadoEquipo estado, Cliente cliente, int wattsFuente, String tipoGabinete) {
        super(codigoOrden, marca, modelo, anioCompra, estado, cliente);
        this.wattsFuente = wattsFuente;
        this.tipoGabinete = tipoGabinete;
    }

    @Override
    public double calcularCosto() {
        double base = 30000;
        if ("Gamer".equalsIgnoreCase(tipoGabinete)) {
            base += 10000;
        }
        return base;
    }

    @Override
    public String getTipoEquipo() {
        return "DESKTOP";
    }

    @Override
    public String generarResumenDiagnostico() {
        return "Desktop " + getMarca() + " " + getModelo() + ", fuente " + wattsFuente + "W, gabinete " + tipoGabinete;
    }

    public int getWattsFuente() { return wattsFuente; }
    public void setWattsFuente(int wattsFuente) { this.wattsFuente = wattsFuente; }

    public String getTipoGabinete() { return tipoGabinete; }
    public void setTipoGabinete(String tipoGabinete) { this.tipoGabinete = tipoGabinete; }
}