package cl.duoc.nexoenvios.dao;

import cl.duoc.nexoenvios.model.Cliente;
import java.util.List;

public interface ClienteDAO {

    void guardar(Cliente cliente) throws PersistenciaException;

    List<Cliente> listarTodos() throws PersistenciaException;
}