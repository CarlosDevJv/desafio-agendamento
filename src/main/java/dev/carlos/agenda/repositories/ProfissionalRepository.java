package dev.carlos.agenda.repositories;

import dev.carlos.agenda.model.entities.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
}
