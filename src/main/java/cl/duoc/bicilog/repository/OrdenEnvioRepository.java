package cl.duoc.bicilog.repository;

//las interfaces dao el repository usa estas y no las clases de mysql
import cl.duoc.bicilog.Excepciones.PersistenciaException;
import cl.duoc.bicilog.dao.OrdenEnvioDAO;
import cl.duoc.bicilog.dao.RemitenteDAO;
//el modelo y la excepcion de reglas de negocio
import cl.duoc.bicilog.model.EnvioDocumentos;
import cl.duoc.bicilog.model.OrdenEnvio;
import cl.duoc.bicilog.Excepciones.ReglaNegocioException;
import cl.duoc.bicilog.model.Remitente;

//para guardar y devolver listas de solicitudes
import java.util.ArrayList;
import java.util.List;

//intermediario entre los controladores y los dao
//aca se revisa si el codigo ya existe y si se paso el limite R3 porque eso se mira en la bd
public class OrdenEnvioRepository {
    //R3: maximo de solicitudes activas por tipo
    public static final int LIMITE_DOCUMENTOS = 10;
    public static final int LIMITE_PAQUETES = 8;

    private final OrdenEnvioDAO ordenDAO;
    private final RemitenteDAO remitenteDAO;
    //lista en memoria con lo que hay en la bd, se rellena con cargar()
    private List<OrdenEnvio> lista = new ArrayList<>();

    //los dao llegan por el constructor los elige HelloApp
    public OrdenEnvioRepository(OrdenEnvioDAO ordenDAO, RemitenteDAO remitenteDAO) {
        this.ordenDAO = ordenDAO;
        this.remitenteDAO = remitenteDAO;
    }

    //vuelve a leer las solicitudes desde la bd
    public void cargar() throws PersistenciaException {
        lista = ordenDAO.listarTodos();
    }

    public List<Remitente> listarRemitentes() throws PersistenciaException {
        return remitenteDAO.listarTodos();
    }

    //EA1: sobrecarga de metodos, hay dos metodos llamados buscar
    //java elige cual usar segun el parametro que se le pasa un texto o un remitente

    //version 1: recibe un texto y busca por codigo o por nombre del remitente
    //si no se escribe nada devuelve la lista completa
    public List<OrdenEnvio> buscar(String texto) throws PersistenciaException{
        String t = "";
        if (texto != null) {
            t = texto.trim().toLowerCase();
        }
        List<OrdenEnvio> resultado = new ArrayList<>();
        for (OrdenEnvio o : lista) {
            if (t.equals("")) {
                resultado.add(o);
            } else if (o.getCodigo().toLowerCase().contains(t)) {
                resultado.add(o);
            } else if (o.getRemitente().getNombre().toLowerCase().contains(t)) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    //version 2: recibe un remitente y devuelve todas sus solicitudes
    public List<OrdenEnvio> buscar(Remitente remitente) {
        List<OrdenEnvio> resultado = new ArrayList<>();
        for (OrdenEnvio o : lista) {
            if (o.getRemitente().getCodigo().equals(remitente.getCodigo())) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    public void registrarOrden(OrdenEnvio orden, boolean remitenteNuevo) throws PersistenciaException {
        //primero las validaciones antes de tocar la bd
        if (buscarPorCodigo(orden.getCodigo()) != null) {
            throw new ReglaNegocioException("Ya existe una solicitud con el codigo " + orden.getCodigo());
        }
        //solo se revisa el remitente si marcaron "Remitente nuevo"
        if (remitenteNuevo) {
            if (remitenteDAO.buscarPorCodigo(orden.getRemitente().getCodigo()) != null) {
                throw new ReglaNegocioException("Ya existe un remitente con el codigo " + orden.getRemitente().getCodigo());
            }
        }
        verificarLimite(orden);

        //el remitente nuevo se guarda primero porque la solicitud lo necesita
        if (remitenteNuevo) {
            remitenteDAO.guardar(orden.getRemitente());
        }
        ordenDAO.guardar(orden);
        cargar();
    }

    public void actualizarOrden(OrdenEnvio orden) throws PersistenciaException{
        if (buscarPorCodigo(orden.getCodigo()) == null) {
            throw new ReglaNegocioException("La solicitud " + orden.getCodigo() + " ya no existe.");
        }
        verificarLimite(orden);
        ordenDAO.actualizar(orden);
        cargar();
    }

    public void eliminarOrden(String codigo) throws PersistenciaException {
        ordenDAO.eliminar(codigo);
        cargar();
    }

    //R3: maximo 10 EnvioDocumentos y 8 EnvioPaquete activos
    //activo es cualquier estado menos Finalizada como que esta en proceso :)
    private void verificarLimite(OrdenEnvio orden) throws PersistenciaException {
        //una solicitud finalizada no cuenta como activa
        if ("Finalizada".equals(orden.getEstado())) {
            return;
        }

        //si se esta editando, la solicitud que ya estaba en la bd
        OrdenEnvio existente = buscarPorCodigo(orden.getCodigo());

        if (orden instanceof EnvioDocumentos) {
            int activas = ordenDAO.contarActivasPorTipo("DOCUMENTO");
            //si la que edito ya estaba activa y era de documentos, la bd ya la cuenta, se resta 1
            if (existente instanceof EnvioDocumentos) {
                if (!"Finalizada".equals(existente.getEstado())) {
                    activas = activas - 1;
                }
            }
            if (activas >= LIMITE_DOCUMENTOS) {
                throw new ReglaNegocioException("Se alcanzo el maximo de " + LIMITE_DOCUMENTOS
                        + " solicitudes activas de tipo EnvioDocumentos.");
            }
        } else {
            int activas = ordenDAO.contarActivasPorTipo("PAQUETE");
            //lo mismo pero para paquetes
            if (existente != null) {
                if (!(existente instanceof EnvioDocumentos)) {
                    if (!"Finalizada".equals(existente.getEstado())) {
                        activas = activas - 1;
                    }
                }
            }
            if (activas >= LIMITE_PAQUETES) {
                throw new ReglaNegocioException("Se alcanzo el maximo de " + LIMITE_PAQUETES
                        + " solicitudes activas de tipo EnvioPaquete.");
            }
        }
    }

    //busca una solicitud en la lista por su codigo, si no esta devuelve null
    private OrdenEnvio buscarPorCodigo(String codigo) {
        for (OrdenEnvio o : lista) {
            if (o.getCodigo().equals(codigo)) {
                return o;
            }
        }
        return null;
    }
}