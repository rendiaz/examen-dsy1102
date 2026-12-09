package cl.duoc.bicilog.dao.impl;

import cl.duoc.bicilog.dao.RemitenteDAO;
import cl.duoc.bicilog.Excepciones.PersistenciaException;
import cl.duoc.bicilog.model.Remitente;
import cl.duoc.bicilog.conexion.ConexionBD;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
public class RemitenteDAOImplement implements RemitenteDAO {
    @Override
    public void guardar(Remitente remitente) throws PersistenciaException  {
        String sql = "INSERT INTO remitente (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection connection = ConexionBD.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, remitente.getCodigo());
            ps.setString(2, remitente.getNombre());
            ps.setString(3, remitente.getCorreo());


            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                // Le pasamos "null" como segundo parámetro para usar el constructor que ya tienen
                throw new PersistenciaException("No se pudo guardar el remitente. 0 filas afectadas.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el remitente en la base de datos", e);
        }
    }

    @Override
    public Remitente buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT * FROM remitente WHERE codigo = ?";

        try (Connection connection = ConexionBD.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Remitente(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el remitente con código: "+ codigo, e);
        }
        return null; //devuelve nulo si no encuentra :p
    }

    @Override
    public List<Remitente> listarTodos() throws PersistenciaException {
        List<Remitente> lista = new ArrayList<>();
        String sql = "SELECT * FROM remitente";

        try (Connection connection = ConexionBD.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Remitente(
                        rs.getString("codigo").trim(),
                        rs.getString("nombre").trim(),
                        rs.getString("correo").trim()
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los remitentes dede la base de datos", e);
        }
        return lista;
    }
}
