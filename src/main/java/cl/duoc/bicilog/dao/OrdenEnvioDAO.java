package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.model.OrdenEnvio;
import cl.duoc.bicilog.Excepciones.PersistenciaException;
import java.util.List;

public interface OrdenEnvioDAO {
    void guardar (OrdenEnvio envio) throws PersistenciaException;
    List<OrdenEnvio> listarTodos() throws  PersistenciaException;
    void actualizar(OrdenEnvio envio) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;

    int contarActivasPorTipo(String tipo) throws PersistenciaException;
}
