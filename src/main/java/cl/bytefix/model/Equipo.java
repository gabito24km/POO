package cl.bytefix.model;

public abstract class Equipo implements Diagnosticable {
    private String codigoOrden;
    private String marca;
    private String modelo;
    private int anioCompra;
    private EstadoEquipo estado;
    private Cliente cliente;

    public Equipo(String codigoOrden, String marca, String modelo, int anioCompra, EstadoEquipo estado, Cliente cliente) {
        this.codigoOrden = codigoOrden;
        this.marca = marca;
        this.modelo = modelo;
        this.anioCompra = anioCompra;
        this.estado = estado;
        this.cliente = cliente;
    }

    public abstract double calcularCosto();

    public double calcularCosto(double porcentajeDescuento) {
        double base = calcularCosto();
        if (porcentajeDescuento <= 0) return base;
        return base - (base * (porcentajeDescuento / 100.0));
    }

    public abstract String getTipoEquipo();

    public String getCodigoOrden() { return codigoOrden; }
    public void setCodigoOrden(String codigoOrden) { this.codigoOrden = codigoOrden; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getAnioCompra() { return anioCompra; }
    public void setAnioCompra(int anioCompra) { this.anioCompra = anioCompra; }

    public EstadoEquipo getEstado() { return estado; }
    public void setEstado(EstadoEquipo estado) { this.estado = estado; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}