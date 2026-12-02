package cl.kcorp.syncpass.api.service;

import cl.kcorp.syncpass.api.common.ApiException;
import cl.kcorp.syncpass.api.dominio.Modelos;
import cl.kcorp.syncpass.api.repository.CatalogoRepository;
import cl.kcorp.syncpass.api.repository.EventoRepository;
import cl.kcorp.syncpass.api.repository.InscripcionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InscripcionService {

    private final InscripcionRepository repo;
    private final CatalogoRepository usuarios;
    private final EventoRepository eventos;

    public InscripcionService(
        InscripcionRepository repo,
        CatalogoRepository usuarios,
        EventoRepository eventos
    ) {
        this.repo = repo;
        this.usuarios = usuarios;
        this.eventos = eventos;
    }

    public List<Modelos.Inscripcion> porUsuario(int idUsuario) {
        return repo.findByUsuario(idUsuario);
    }

    public List<Modelos.Inscripcion> porEvento(int idEvento) {
        return repo.findByEvento(idEvento);
    }

    public Modelos.Inscripcion obtener(int id) {
        return repo.findById(id)
            .orElseThrow(() -> ApiException.noEncontrado("No existe la inscripción " + id));
    }

    @Transactional
    public Modelos.Inscripcion inscribir(int idUsuario, int idEvento) {
        if (usuarios.usuarioPorId(idUsuario).isEmpty()) {
            throw ApiException.noEncontrado("No existe el usuario " + idUsuario);
        }
        if (!eventos.existe(idEvento)) {
            throw ApiException.noEncontrado("No existe el evento " + idEvento);
        }
        int id = repo.inscribir(idUsuario, idEvento);
        return obtener(id);
    }

    @Transactional
    public boolean desinscribir(int idUsuario, int idEvento) {
        if (!repo.desinscribir(idUsuario, idEvento)) {
            throw ApiException.noEncontrado("No hay una inscripción de ese usuario en el evento.");
        }
        return true;
    }
}
