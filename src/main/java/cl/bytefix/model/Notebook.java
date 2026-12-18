package cl.bytefix.model;

public class Notebook extends Equipo {
    private double pantallaPulgadas;
    private boolean incluyeCargador;

    public Notebook(String codigoOrden, String marca, String modelo, int anioCompra,
                    EstadoEquipo estado, Cliente cliente, double pantallaPulgadas, boolean incluyeCargador) {
        super(codigoOrden, marca, modelo, anioCompra, estado, cliente);
        this.pantallaPulgadas = pantallaPulgadas;
        this.incluyeCargador = incluyeCargador;
    }

    @Override
    public double calcularCosto() {
        return 25000 + (incluyeCargador ? 8000 : 0);
    }

    @Override
    public String getTipoEquipo() {
        return "NOTEBOOK";
    }

    @Override
    public String generarResumenDiagnostico() {
        return "Notebook " + getMarca() + " " + getModelo() + " (" + pantallaPulgadas + "\"), cargador: " + (incluyeCargador ? "Sí" : "No");
    }

    public double getPantallaPulgadas() { return pantallaPulgadas; }
    public void setPantallaPulgadas(double pantallaPulgadas) { this.pantallaPulgadas = pantallaPulgadas; }

    public boolean isIncluyeCargador() { return incluyeCargador; }
    public void setIncluyeCargador(boolean incluyeCargador) { this.incluyeCargador = incluyeCargador; }
}