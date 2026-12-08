package cl.duoc.bicilog.dao;


import cl.duoc.bicilog.model.Remitente;
import cl.duoc.bicilog.Excepciones.PersistenciaException;
import java.util.List;

public interface RemitenteDAO {
    void guardar(Remitente remitente) throws PersistenciaException;
    Remitente buscarPorCodigo(String codigo) throws PersistenciaException;
    List<Remitente> listarTodos() throws PersistenciaException;
}
