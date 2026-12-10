package cl.duoc.nexoenvios.dao;

import cl.duoc.nexoenvios.model.Envio;

import java.util.List;
import java.util.Optional;

public interface EnvioDAO {

    void guardar(Envio envio) throws PersistenciaException;

    List<Envio> listarTodos() throws PersistenciaException;

    Optional<Envio> buscarPorCodigo(String codigoSeguimiento) throws PersistenciaException;

    List<Envio> buscar(String texto, String tipoFiltro) throws PersistenciaException;

    void actualizar(Envio envio) throws PersistenciaException;

    void avanzarEstado(String codigoSeguimiento, String estadoActual, String siguienteEstado)
            throws PersistenciaException;

    void eliminar(String codigoSeguimiento) throws PersistenciaException;
}