package dev.carlos.agenda.repositories;

import dev.carlos.agenda.model.entities.Agenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public interface AgendaRepository extends JpaRepository<Agenda, Long> {

    @Query("""
            SELECT agenda
            FROM Agenda agenda
            WHERE dataHoraInicio >= :inicio AND dataHoraInicio < :fim AND statusConsulta in ('CONCLUIDA', 'AGENDADA')
            """)
    List<Agenda> horariosDoDia(@Param("inicio") OffsetDateTime inicio, @Param("fim") OffsetDateTime fim);
}
