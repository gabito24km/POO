package cl.bytefix.repository;

import cl.bytefix.dao.EquipoDAO;
import cl.bytefix.model.Equipo;
import java.util.List;

public class EquipoRepository {

    private final EquipoDAO equipoDAO;

    public EquipoRepository(EquipoDAO equipoDAO) {
        this.equipoDAO = equipoDAO;
    }

    public List<Equipo> obtenerTodos() {
        return equipoDAO.listarTodos();
    }

    public boolean guardar(Equipo equipo) {
        return equipoDAO.insertar(equipo);
    }

    public boolean editar(Equipo equipo) {
        return equipoDAO.actualizar(equipo);
    }

    public boolean borrar(String codigoOrden) {
        return equipoDAO.eliminar(codigoOrden);
    }
}