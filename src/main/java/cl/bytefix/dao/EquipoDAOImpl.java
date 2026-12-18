package cl.bytefix.dao;

import cl.bytefix.db.ConexionBD;
import cl.bytefix.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAOImpl implements EquipoDAO {

    private void asegurarCliente(Connection conn, Cliente cliente) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM cliente WHERE rut = ?";
        try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
            psCheck.setString(1, cliente.getRut());
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    String insertSql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
                    try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
                        psInsert.setString(1, cliente.getRut());
                        psInsert.setString(2, cliente.getNombreCompleto());
                        psInsert.setString(3, cliente.getTelefono());
                        psInsert.executeUpdate();
                    }
                }
            }
        }
    }

    @Override
    public List<Equipo> listarTodos() {
        List<Equipo> lista = new ArrayList<>();
        String sql = "SELECT e.*, c.nombre_completo, c.telefono "
                   + "FROM equipo e "
                   + "JOIN cliente c ON e.rut_cliente = c.rut";

        try {
            Connection conn = ConexionBD.getInstancia().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String codigo = rs.getString("codigo_orden");
                String tipo = rs.getString("tipo_equipo");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                int anio = rs.getInt("anio_compra");
                EstadoEquipo estado = EstadoEquipo.valueOf(rs.getString("estado"));

                Cliente cliente = new Cliente(
                        rs.getString("rut_cliente"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );

                Equipo eq = null;
                if (tipo.equals("NOTEBOOK")) {
                    double pulgadas = rs.getDouble("pantalla_pulgadas");
                    boolean cargador = rs.getInt("incluye_cargador") == 1;
                    eq = new Notebook(codigo, marca, modelo, anio, estado, cliente, pulgadas, cargador);
                } else if (tipo.equals("DESKTOP")) {
                    int watts = rs.getInt("watts_fuente");
                    String gabinete = rs.getString("tipo_gabinete");
                    eq = new Desktop(codigo, marca, modelo, anio, estado, cliente, watts, gabinete);
                } else if (tipo.equals("CONSOLA")) {
                    int gb = rs.getInt("almacenamiento_gb");
                    int controles = rs.getInt("cantidad_controles");
                    eq = new Consola(codigo, marca, modelo, anio, estado, cliente, gb, controles);
                }

                if (eq != null) {
                    lista.add(eq);
                }
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error al listar equipos: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean insertar(Equipo eq) {
        String sql = "INSERT INTO equipo (codigo_orden, tipo_equipo, marca, modelo, anio_compra, "
                   + "estado, costo_estimado, rut_cliente, pantalla_pulgadas, incluye_cargador, "
                   + "watts_fuente, tipo_gabinete, almacenamiento_gb, cantidad_controles) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = ConexionBD.getInstancia().getConnection();
            asegurarCliente(conn, eq.getCliente());
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, eq.getCodigoOrden());
            ps.setString(2, eq.getTipoEquipo());
            ps.setString(3, eq.getMarca());
            ps.setString(4, eq.getModelo());
            ps.setInt(5, eq.getAnioCompra());
            ps.setString(6, eq.getEstado().name());
            ps.setDouble(7, eq.calcularCosto());
            ps.setString(8, eq.getCliente().getRut());

            ps.setNull(9, Types.DOUBLE);
            ps.setNull(10, Types.INTEGER);
            ps.setNull(11, Types.INTEGER);
            ps.setNull(12, Types.VARCHAR);
            ps.setNull(13, Types.INTEGER);
            ps.setNull(14, Types.INTEGER);

            if (eq instanceof Notebook) {
                Notebook nb = (Notebook) eq;
                ps.setDouble(9, nb.getPantallaPulgadas());
                ps.setInt(10, nb.isIncluyeCargador() ? 1 : 0);
            } else if (eq instanceof Desktop) {
                Desktop pc = (Desktop) eq;
                ps.setInt(11, pc.getWattsFuente());
                ps.setString(12, pc.getTipoGabinete());
            } else if (eq instanceof Consola) {
                Consola co = (Consola) eq;
                ps.setInt(13, co.getAlmacenamientoGb());
                ps.setInt(14, co.getCantidadControles());
            }

            int filas = ps.executeUpdate();
            ps.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar equipo: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean actualizar(Equipo eq) {
        String sql = "UPDATE equipo SET marca=?, modelo=?, anio_compra=?, estado=?, costo_estimado=?, "
                   + "rut_cliente=?, pantalla_pulgadas=?, incluye_cargador=?, watts_fuente=?, "
                   + "tipo_gabinete=?, almacenamiento_gb=?, cantidad_controles=? "
                   + "WHERE codigo_orden=?";

        try {
            Connection conn = ConexionBD.getInstancia().getConnection();
            asegurarCliente(conn, eq.getCliente());
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, eq.getMarca());
            ps.setString(2, eq.getModelo());
            ps.setInt(3, eq.getAnioCompra());
            ps.setString(4, eq.getEstado().name());
            ps.setDouble(5, eq.calcularCosto());
            ps.setString(6, eq.getCliente().getRut());

            ps.setNull(7, Types.DOUBLE);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.INTEGER);
            ps.setNull(12, Types.INTEGER);

            if (eq instanceof Notebook) {
                Notebook nb = (Notebook) eq;
                ps.setDouble(7, nb.getPantallaPulgadas());
                ps.setInt(8, nb.isIncluyeCargador() ? 1 : 0);
            } else if (eq instanceof Desktop) {
                Desktop pc = (Desktop) eq;
                ps.setInt(9, pc.getWattsFuente());
                ps.setString(10, pc.getTipoGabinete());
            } else if (eq instanceof Consola) {
                Consola co = (Consola) eq;
                ps.setInt(11, co.getAlmacenamientoGb());
                ps.setInt(12, co.getCantidadControles());
            }

            ps.setString(13, eq.getCodigoOrden());

            int filas = ps.executeUpdate();
            ps.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar equipo: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(String codigoOrden) {
        String sql = "DELETE FROM equipo WHERE codigo_orden = ?";
        try {
            Connection conn = ConexionBD.getInstancia().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, codigoOrden);

            int filas = ps.executeUpdate();
            ps.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar equipo: " + e.getMessage());
            return false;
        }
    }
}