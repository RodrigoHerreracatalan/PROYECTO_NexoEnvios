package cl.duoc.nexoenvios.dao;

import cl.duoc.nexoenvios.conexion.ConexionBD;
import cl.duoc.nexoenvios.model.Cliente;
import cl.duoc.nexoenvios.model.Envio;
import cl.duoc.nexoenvios.model.EnvioEstandar;
import cl.duoc.nexoenvios.model.EnvioExpress;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a los datos de NexoEnvíos usando MySQL y JDBC.
 * Implementa el contrato EnvioDAO y encapsula las excepciones en PersistenciaException.
 */
public class MySqlEnvioDAO implements EnvioDAO {

    // Valores iniciales y de catálogo según el script de nexoenvios.
    private static final int ESTADO_INICIAL_ID = 1;
    private static final String ESTADO_INICIAL_NOMBRE = "En Bodega";
    private static final String ESTADO_FINAL_NOMBRE = "Entregado";
    private static final DateTimeFormatter FORMATO_FECHA_MODELO = DateTimeFormatter.ofPattern("dd/MM/yy");

    private static final String SQL_BASE_SELECT = """
            SELECT e.codigo_seguimiento,
                   e.id_cliente,
                   e.id_tipo,
                   t.descripcion AS tipo_descripcion,
                   e.id_destino,
                   d.descripcion AS destino_descripcion,
                   e.id_estado,
                   es.descripcion AS estado_descripcion,
                   es.orden AS estado_orden,
                   e.peso_kg,
                   e.fecha_envio,
                   e.tipo_embalaje,
                   e.requiere_firma,
                   e.franja_horaria,
                   e.prioridad,
                   e.garantia,
                   c.rut,
                   c.nombre_completo,
                   c.correo,
                   c.telefono
              FROM envio e
              INNER JOIN cliente c ON e.id_cliente = c.id_cliente
              INNER JOIN tipo_envio t ON e.id_tipo = t.id_tipo
              INNER JOIN destino_envio d ON e.id_destino = d.id_destino
              INNER JOIN estado_envio es ON e.id_estado = es.id_estado
            """;

    private static final String SQL_INSERTAR = """
            INSERT INTO envio
                (codigo_seguimiento, id_cliente, id_tipo, id_destino, id_estado,
                 peso_kg, fecha_envio, tipo_embalaje, requiere_firma,
                 franja_horaria, prioridad, garantia)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR = """
            UPDATE envio
               SET id_cliente = ?,
                   id_destino = ?,
                   peso_kg = ?,
                   fecha_envio = ?,
                   tipo_embalaje = ?,
                   requiere_firma = ?,
                   franja_horaria = ?,
                   prioridad = ?,
                   garantia = ?
             WHERE codigo_seguimiento = ?
            """;

    private static final String SQL_ELIMINAR = """
            DELETE FROM envio
             WHERE codigo_seguimiento = ?
            """;

    private static final String SQL_OBTENER_ESTADO_ACTUAL = """
            SELECT es.id_estado, es.descripcion, es.orden
              FROM envio e
              INNER JOIN estado_envio es ON e.id_estado = es.id_estado
             WHERE e.codigo_seguimiento = ?
            """;

    private static final String SQL_OBTENER_ESTADO_POR_DESC = """
            SELECT id_estado, descripcion, orden
              FROM estado_envio
             WHERE LOWER(descripcion) = LOWER(?)
            """;

    private static final String SQL_ACTUALIZAR_ESTADO = """
            UPDATE envio
               SET id_estado = ?
             WHERE codigo_seguimiento = ?
            """;

    private static final String SQL_BUSCAR_ID_TIPO = """
            SELECT id_tipo
              FROM tipo_envio
             WHERE LOWER(descripcion) = LOWER(?)
            """;

    private static final String SQL_BUSCAR_DESTINOS = """
            SELECT id_destino, descripcion
              FROM destino_envio
            """;

    @Override
    public void guardar(Envio envio) throws PersistenciaException {
        if (envio == null) {
            throw new PersistenciaException("No se pudo guardar: envío no informado.");
        }
        if (envio.getCliente() == null) {
            throw new PersistenciaException("No se pudo guardar: el envío debe tener un cliente asociado.");
        }

        try (Connection conexion = ConexionBD.getConnection()) {
            int idCliente = resolverIdCliente(conexion, envio.getCliente());
            int idTipo = resolverIdTipo(conexion, envio.getTipo());
            int idDestino = resolverIdDestino(conexion, envio.getDestino());
            Date fechaSql = convertirFechaModeloASql(envio.getFechaEnvio());

            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)) {
                sentencia.setString(1, envio.getCodigoSeguimiento());
                sentencia.setInt(2, idCliente);
                sentencia.setInt(3, idTipo);
                sentencia.setInt(4, idDestino);
                sentencia.setInt(5, ESTADO_INICIAL_ID);
                sentencia.setDouble(6, envio.getPesoKg());
                sentencia.setDate(7, fechaSql);

                asignarCamposSubtipo(sentencia, envio, 8);

                int filas = sentencia.executeUpdate();
                if (filas != 1) {
                    throw new PersistenciaException("No se pudo insertar el envío en la base de datos.");
                }
                envio.setEstado(ESTADO_INICIAL_NOMBRE);
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("No se pueden repetir los códigos de envío.");
            }
            throw new PersistenciaException("No fue posible guardar el envío en la base de datos.", e);
        }
    }

    @Override
    public List<Envio> listarTodos() throws PersistenciaException {
        List<Envio> envios = new ArrayList<>();
        String sql = SQL_BASE_SELECT + " ORDER BY e.codigo_seguimiento ASC";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultados = sentencia.executeQuery()) {

            while (resultados.next()) {
                envios.add(mapearEnvio(resultados));
            }
            return envios;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener los envíos desde la base de datos.", e);
        }
    }

    @Override
    public Optional<Envio> buscarPorCodigo(String codigoSeguimiento) throws PersistenciaException {
        if (codigoSeguimiento == null || codigoSeguimiento.isBlank()) {
            return Optional.empty();
        }

        String sql = SQL_BASE_SELECT + " WHERE e.codigo_seguimiento = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigoSeguimiento.trim());

            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    return Optional.of(mapearEnvio(resultados));
                }
                return Optional.empty();
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible buscar el envío por código.", e);
        }
    }

    @Override
    public List<Envio> buscar(String texto, String tipoFiltro) throws PersistenciaException {
        List<Envio> envios = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SQL_BASE_SELECT).append(" WHERE 1=1 ");
        List<Object> parametros = new ArrayList<>();

        String textoLimpio = (texto == null) ? "" : texto.trim();
        if (!textoLimpio.isEmpty()) {
            sql.append("""
                    AND (
                        LOWER(e.codigo_seguimiento) LIKE LOWER(?)
                        OR LOWER(c.rut) LIKE LOWER(?)
                        OR LOWER(c.nombre_completo) LIKE LOWER(?)
                    )
                    """);
            String patron = "%" + textoLimpio + "%";
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
        }

        boolean filtrarPorTipo = tipoFiltro != null
                && !tipoFiltro.isBlank()
                && !"Todos".equalsIgnoreCase(tipoFiltro.trim());

        if (filtrarPorTipo) {
            sql.append(" AND LOWER(t.descripcion) = LOWER(?) ");
            parametros.add(tipoFiltro.trim());
        }

        sql.append(" ORDER BY e.codigo_seguimiento ASC ");

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                sentencia.setObject(i + 1, parametros.get(i));
            }

            try (ResultSet resultados = sentencia.executeQuery()) {
                while (resultados.next()) {
                    envios.add(mapearEnvio(resultados));
                }
            }
            return envios;

        } catch (Exception e) {
            throw new PersistenciaException(
                    "No fue posible filtrar los envíos desde la base de datos: " + e.getMessage(), e
            );
        }
    }

    @Override
    public void actualizar(Envio envio) throws PersistenciaException {
        if (envio == null || envio.getCodigoSeguimiento() == null || envio.getCodigoSeguimiento().isBlank()) {
            throw new PersistenciaException("No se pudo actualizar: código de seguimiento inválido.");
        }

        try (Connection conexion = ConexionBD.getConnection()) {
            EstadoInfo estadoActualBd = obtenerEstadoActual(conexion, envio.getCodigoSeguimiento());
            if (estadoActualBd == null) {
                throw new PersistenciaException("No se pudo actualizar: el envío no existe en la base de datos.");
            }
            if (ESTADO_FINAL_NOMBRE.equalsIgnoreCase(estadoActualBd.descripcion)) {
                throw new PersistenciaException("No se puede editar un envío que ya fue Entregado.");
            }

            int idCliente = resolverIdCliente(conexion, envio.getCliente());
            int idDestino = resolverIdDestino(conexion, envio.getDestino());
            Date fechaSql = convertirFechaModeloASql(envio.getFechaEnvio());

            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
                sentencia.setInt(1, idCliente);
                sentencia.setInt(2, idDestino);
                sentencia.setDouble(3, envio.getPesoKg());
                sentencia.setDate(4, fechaSql);

                asignarCamposSubtipo(sentencia, envio, 5);
                sentencia.setString(10, envio.getCodigoSeguimiento());

                int filas = sentencia.executeUpdate();
                if (filas != 1) {
                    throw new PersistenciaException("No se pudo actualizar el envío en la base de datos.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el envío en la base de datos.", e);
        }
    }

    @Override
    public void avanzarEstado(String codigoSeguimiento, String estadoActual, String siguienteEstado)
            throws PersistenciaException {
        if (codigoSeguimiento == null || codigoSeguimiento.isBlank()) {
            throw new PersistenciaException("No se pudo avanzar el estado: código de seguimiento inválido.");
        }

        try (Connection conexion = ConexionBD.getConnection()) {
            EstadoInfo actualBd = obtenerEstadoActual(conexion, codigoSeguimiento);
            if (actualBd == null) {
                throw new PersistenciaException("El envío no existe en la base de datos.");
            }

            if (estadoActual != null && !estadoActual.isBlank()
                    && !actualBd.descripcion.equalsIgnoreCase(estadoActual.trim())) {
                throw new PersistenciaException(
                        "El estado actual en BD (" + actualBd.descripcion
                                + ") no coincide con el estado esperado (" + estadoActual + ").");
            }

            EstadoInfo siguienteBd = obtenerEstadoPorDescripcion(conexion, siguienteEstado);
            if (siguienteBd == null) {
                throw new PersistenciaException("El estado destino '" + siguienteEstado + "' no existe.");
            }

            // Regla R1: solo avanza al siguiente estado inmediato según el orden definido.
            if (siguienteBd.orden != actualBd.orden + 1) {
                throw new PersistenciaException(
                        "Transición inválida: desde '" + actualBd.descripcion
                                + "' solo se puede pasar al siguiente estado en el orden.");
            }

            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
                sentencia.setInt(1, siguienteBd.idEstado);
                sentencia.setString(2, codigoSeguimiento);
                if (sentencia.executeUpdate() != 1) {
                    throw new PersistenciaException("No se pudo actualizar el estado del envío.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible avanzar el estado del envío.", e);
        }
    }

    @Override
    public void eliminar(String codigoSeguimiento) throws PersistenciaException {
        if (codigoSeguimiento == null || codigoSeguimiento.isBlank()) {
            throw new PersistenciaException("No se pudo eliminar: código de seguimiento inválido.");
        }

        try (Connection conexion = ConexionBD.getConnection()) {
            EstadoInfo actualBd = obtenerEstadoActual(conexion, codigoSeguimiento);
            if (actualBd == null) {
                throw new PersistenciaException("No se pudo eliminar: el envío no existe en la base de datos.");
            }
            if (ESTADO_FINAL_NOMBRE.equalsIgnoreCase(actualBd.descripcion)) {
                throw new PersistenciaException("No se puede eliminar un envío que ya fue Entregado.");
            }

            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
                sentencia.setString(1, codigoSeguimiento);
                if (sentencia.executeUpdate() != 1) {
                    throw new PersistenciaException("No se pudo eliminar el envío en la base de datos.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el envío en la base de datos.", e);
        }
    }

    /**
     * Asigna los 5 campos propios del subtipo (Estándar o Express) colocando NULL
     * en los atributos que no corresponden al tipo del envío.
     */
    private void asignarCamposSubtipo(PreparedStatement sentencia, Envio envio, int indiceInicio)
            throws SQLException, PersistenciaException {

        if (envio instanceof EnvioEstandar estandar) {
            sentencia.setString(indiceInicio, estandar.getTipoEmbalaje());
            sentencia.setBoolean(indiceInicio + 1, estandar.isFirmaRecepcion());
            sentencia.setNull(indiceInicio + 2, Types.VARCHAR);
            sentencia.setNull(indiceInicio + 3, Types.INTEGER);
            sentencia.setNull(indiceInicio + 4, Types.BOOLEAN);

        } else if (envio instanceof EnvioExpress express) {
            sentencia.setNull(indiceInicio, Types.VARCHAR);
            sentencia.setNull(indiceInicio + 1, Types.BOOLEAN);
            sentencia.setString(indiceInicio + 2, express.getFranjaHoraria());
            sentencia.setInt(indiceInicio + 3, express.getPrioridad());
            sentencia.setBoolean(indiceInicio + 4, express.isTieneGarantia());

        } else {
            throw new PersistenciaException("No se pudo persistir: tipo de envío no reconocido.");
        }
    }

    /**
     * Reconstruye la instancia concreta (EnvioEstandar o EnvioExpress) y su Cliente asociado.
     */
    private Envio mapearEnvio(ResultSet resultados) throws SQLException {
        String codigo = resultados.getString("codigo_seguimiento");
        String tipo = resultados.getString("tipo_descripcion");
        String destinoBd = resultados.getString("destino_descripcion");
        String estado = resultados.getString("estado_descripcion");
        double pesoKg = resultados.getDouble("peso_kg");

        Date fechaSql = resultados.getDate("fecha_envio");
        String fechaModelo = (fechaSql != null)
                ? fechaSql.toLocalDate().format(FORMATO_FECHA_MODELO)
                : "";

        // Envio.setDestino valida "Santiago" o "Region" (sin tilde).
        String destinoModelo = "region".equals(normalizarTexto(destinoBd))
                ? "Region"
                : "Santiago";

        Cliente cliente = new Cliente(
                resultados.getString("rut"),
                resultados.getString("nombre_completo"),
                resultados.getString("telefono")
        );

        Envio envio;
        if ("Express".equalsIgnoreCase(tipo)) {
            String franja = resultados.getString("franja_horaria");
            int prioridad = resultados.getInt("prioridad");
            boolean garantia = resultados.getBoolean("garantia");
            envio = new EnvioExpress(codigo, cliente, pesoKg, destinoModelo, fechaModelo, franja, prioridad, garantia);
        } else {
            String embalaje = resultados.getString("tipo_embalaje");
            boolean firma = resultados.getBoolean("requiere_firma");
            envio = new EnvioEstandar(codigo, cliente, pesoKg, destinoModelo, fechaModelo, embalaje, firma);
        }

        envio.setEstado(estado);
        return envio;
    }

    private int resolverIdCliente(Connection conexion, Cliente cliente) throws SQLException, PersistenciaException {
        if (cliente == null || cliente.getRut() == null || cliente.getRut().isBlank()) {
            throw new PersistenciaException("Cliente o RUT no informado.");
        }
        String sql = "SELECT id_cliente FROM cliente WHERE rut = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cliente.getRut().trim().toUpperCase());
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    return resultados.getInt("id_cliente");
                }
            }
        }
        throw new PersistenciaException("No se encontró el cliente con RUT " + cliente.getRut() + " en la base de datos.");
    }

    private int resolverIdTipo(Connection conexion, String tipoDescripcion) throws SQLException, PersistenciaException {
        if (tipoDescripcion == null || tipoDescripcion.isBlank()) {
            throw new PersistenciaException("Tipo de envío no informado.");
        }
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_ID_TIPO)) {
            sentencia.setString(1, tipoDescripcion.trim());
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    return resultados.getInt("id_tipo");
                }
            }
        }
        throw new PersistenciaException("Tipo de envío no encontrado en la base de datos: " + tipoDescripcion);
    }

    private int resolverIdDestino(Connection conexion, String destinoDescripcion) throws SQLException, PersistenciaException {
        if (destinoDescripcion == null || destinoDescripcion.isBlank()) {
            throw new PersistenciaException("Destino no informado.");
        }
        String objetivo = normalizarTexto(destinoDescripcion);

        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_DESTINOS);
             ResultSet resultados = sentencia.executeQuery()) {
            while (resultados.next()) {
                String descBd = resultados.getString("descripcion");
                if (normalizarTexto(descBd).equals(objetivo)) {
                    return resultados.getInt("id_destino");
                }
            }
        }
        throw new PersistenciaException("Destino no encontrado en la base de datos: " + destinoDescripcion);
    }

    private EstadoInfo obtenerEstadoActual(Connection conexion, String codigoSeguimiento) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_OBTENER_ESTADO_ACTUAL)) {
            sentencia.setString(1, codigoSeguimiento);
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    return new EstadoInfo(
                            resultados.getInt("id_estado"),
                            resultados.getString("descripcion"),
                            resultados.getInt("orden")
                    );
                }
                return null;
            }
        }
    }

    private EstadoInfo obtenerEstadoPorDescripcion(Connection conexion, String descripcion) throws SQLException {
        if (descripcion == null || descripcion.isBlank()) {
            return null;
        }
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_OBTENER_ESTADO_POR_DESC)) {
            sentencia.setString(1, descripcion.trim());
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    return new EstadoInfo(
                            resultados.getInt("id_estado"),
                            resultados.getString("descripcion"),
                            resultados.getInt("orden")
                    );
                }
                return null;
            }
        }
    }

    private Date convertirFechaModeloASql(String fechaTexto) throws PersistenciaException {
        if (fechaTexto == null || fechaTexto.isBlank()) {
            throw new PersistenciaException("La fecha de envío es obligatoria (formato dd/MM/yy).");
        }
        try {
            LocalDate fecha = LocalDate.parse(fechaTexto.trim(), FORMATO_FECHA_MODELO);
            return Date.valueOf(fecha);
        } catch (DateTimeParseException e) {
            throw new PersistenciaException("Formato de fecha inválido. Usa dd/MM/yy (ej: 10/12/26).", e);
        }
    }

    private String normalizarTexto(String texto) {
        String sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase();
    }

    private record EstadoInfo(int idEstado, String descripcion, int orden) {
    }
}