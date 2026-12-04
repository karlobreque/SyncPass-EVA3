package com.duoc.cursos.repository;

import com.duoc.cursos.model.EventoResponsable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventoResponsableRepository extends JpaRepository<EventoResponsable, Long> {
    List<EventoResponsable> findByEvento_IdEvento(Long idEvento);

    void deleteByEvento_IdEvento(Long idEvento);
}
