package cl.bytefix.model;

public class Consola extends Equipo {
    private int almacenamientoGb;
    private int cantidadControles;

    public Consola(String codigoOrden, String marca, String modelo, int anioCompra,
                   EstadoEquipo estado, Cliente cliente, int almacenamientoGb, int cantidadControles) {
        super(codigoOrden, marca, modelo, anioCompra, estado, cliente);
        this.almacenamientoGb = almacenamientoGb;
        this.cantidadControles = cantidadControles;
    }

    @Override
    public double calcularCosto() {
        return 22000 + (cantidadControles * 4000);
    }

    @Override
    public String getTipoEquipo() {
        return "CONSOLA";
    }

    @Override
    public String generarResumenDiagnostico() {
        return "Consola " + getMarca() + " " + getModelo() + " (" + almacenamientoGb + " GB, " + cantidadControles + " controles)";
    }

    public int getAlmacenamientoGb() { return almacenamientoGb; }
    public void setAlmacenamientoGb(int almacenamientoGb) { this.almacenamientoGb = almacenamientoGb; }

    public int getCantidadControles() { return cantidadControles; }
    public void setCantidadControles(int cantidadControles) { this.cantidadControles = cantidadControles; }
}