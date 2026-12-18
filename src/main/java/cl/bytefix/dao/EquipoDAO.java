package cl.bytefix.dao;

import cl.bytefix.model.Equipo;
import java.util.List;

public interface EquipoDAO {
    List<Equipo> listarTodos();
    boolean insertar(Equipo equipo);
    boolean actualizar(Equipo equipo);
    boolean eliminar(String codigoOrden);
}