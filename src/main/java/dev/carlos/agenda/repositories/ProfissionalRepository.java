package dev.carlos.agenda.repositories;

import dev.carlos.agenda.model.entities.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
    @Query("""
            SELECT profissional
            FROM Profissional profissional 
            WHERE profissional.nome = :nome
            """)
    Profissional findByNome(@Param("nome") String nome);
}
