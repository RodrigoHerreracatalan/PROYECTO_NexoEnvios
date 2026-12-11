package cl.duoc.nexoenvios.dao;

import cl.duoc.nexoenvios.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDAO {

    void guardar(Cliente cliente) throws PersistenciaException;

    List<Cliente> listarTodos() throws PersistenciaException;

    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;
}