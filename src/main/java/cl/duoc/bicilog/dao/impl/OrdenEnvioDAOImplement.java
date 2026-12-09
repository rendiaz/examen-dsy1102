package cl.duoc.bicilog.dao.impl;

import cl.duoc.bicilog.dao.OrdenEnvioDAO;
import cl.duoc.bicilog.Excepciones.PersistenciaException;
import cl.duoc.bicilog.model.*;
import cl.duoc.bicilog.conexion.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenEnvioDAOImplement implements OrdenEnvioDAO{

    private int obtenerIdRemitente(Connection connection, String codigoRemitente) throws SQLException{
        String sql = "SELECT id FROM remitente WHERE codigo = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, codigoRemitente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                } else {
                    throw  new SQLException("El remitente con código " + codigoRemitente + " no existe en la BD.");
                }
            }
        }
    }

    @Override
    public void guardar(OrdenEnvio envio) throws PersistenciaException {
        String sql = "INSERT INTO orden_envio (codigo, tipo, descripcion, cantidad_envios, estado, id_remitente, kilometros, prioridad, tamano, proteccion) "
                + "VALUES (?, ?, ?, ? ,? ,? ,? ,? ,? ,?)";
        try (Connection connection = ConexionBD.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            int idRemitente = obtenerIdRemitente(connection, envio.getRemitente().getCodigo());
            ps.setString(1, envio.getCodigo());
            ps.setString(3, envio.getDescripcion());
            ps.setInt(4, envio.getCantidadEnvios());
            ps.setString(5, envio.getEstado());
            ps.setInt(6, idRemitente);

            if (envio instanceof EnvioDocumentos) {
                EnvioDocumentos doc = (EnvioDocumentos) envio;
                ps.setString(2, "DOCUMENTO");
                ps.setInt(7, doc.getKilometros());
                ps.setString(8, doc.getPrioridad());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
            }  else if (envio instanceof EnvioPaquete){
                EnvioPaquete paq = (EnvioPaquete) envio;
                ps.setString(2, "PAQUETE");
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, paq.getTamanio());
                ps.setString(10, paq.getProteccion());
            }
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se pudo registrar la solicitud. 0 filas afectadas.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar la solicitud en la base de datos.", e);
        }
    }

    @Override
    public List<OrdenEnvio> listarTodos() throws PersistenciaException {
        List<OrdenEnvio> lista = new ArrayList<>();
        String sql = "SELECT o.*, r.codigo AS remitente_codigo, r.nombre AS remitente_nombre, r.correo AS remitente_correo " +
                "FROM orden_envio o JOIN remitente r ON o.id_remitente = r.id";
        try (Connection connection = ConexionBD.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Remitente remitente = new Remitente(
                        rs.getString("remitente_codigo").trim(),
                        rs.getString("remitente_nombre").trim(),
                        rs.getString("remitente_correo").trim()
                );

                String tipo = rs.getString("tipo");
                OrdenEnvio envio = null;

                if ("DOCUMENTO".equals(tipo)) {
                    envio = new EnvioDocumentos(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_envios"),
                            remitente,
                            rs.getInt("kilometros"),
                            rs.getString("prioridad")
                    );
                } else if ("PAQUETE".equals(tipo)) {
                    envio = new EnvioPaquete(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_envios"),
                            remitente,
                            rs.getString("tamano"),
                            rs.getString("proteccion")
                    );

                }
                if (envio != null) {
                    envio.setEstado(rs.getString("estado"));
                    lista.add(envio);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las solicitudes", e);

        }
        return lista;
    }
    @Override
    public void actualizar(OrdenEnvio envio) throws PersistenciaException {
            String sql = "UPDATE  orden_envio SET descripcion = ?, cantidad_envios=?, estado=?, kilometros=?, prioridad=?, tamano=?, proteccion =? WHERE codigo=?";
            try (Connection connection = ConexionBD.getConnection();
                 PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setString(1, envio.getDescripcion());
                ps.setInt(2, envio.getCantidadEnvios());
                ps.setString(3, envio.getEstado());


                if (envio instanceof EnvioDocumentos) {
                    EnvioDocumentos doc = (EnvioDocumentos) envio;
                    ps.setInt(4, doc.getKilometros());
                    ps.setString(5, doc.getPrioridad());
                    ps.setNull(6, Types.VARCHAR);
                    ps.setNull(7, Types.VARCHAR);
                }  else if (envio instanceof EnvioPaquete){
                    EnvioPaquete paq = (EnvioPaquete) envio;
                    ps.setNull(4, Types.INTEGER);
                    ps.setNull(5, Types.VARCHAR);
                    ps.setString(6, paq.getTamanio());
                    ps.setString(7, paq.getProteccion());
                }
                ps.setString(8, envio.getCodigo());
                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    throw new PersistenciaException("No se pudo actualizar la solicitud " + envio.getCodigo() + ". Puede que ya no exista.", null);
                }
            } catch (SQLException e) {
                throw new PersistenciaException("Error al actualizar la solicitud" +  envio.getCodigo(), e);
            }
        }


    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM orden_envio WHERE codigo = ?";
        try (Connection connection = ConexionBD.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, codigo);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se pudo eliminar la solicitud " + codigo + ". No se encontró en la base de datos.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la solicitud" +  codigo, e);
        }
    }

    @Override
    public int contarActivasPorTipo(String tipo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM orden_envio where tipo = ? and estado != 'Finalizada'";
        try (Connection connection = ConexionBD.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
             ps.setString(1, tipo);
             try (ResultSet rs = ps.executeQuery()){
                 if(rs.next()) {
                     return rs.getInt(1);
                 }
             }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar las solicitudes de tipo " + tipo, e);
        }
        return 0;
    }
}
