package dev.carlos.agenda.model.entities;

import dev.carlos.agenda.model.dto.Agendamento;
import dev.carlos.agenda.model.entities.enums.StatusConsulta;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.*;
import java.util.Set;

@NoArgsConstructor @AllArgsConstructor @Setter @Getter
@Entity
@Table(name = "agenda")
public class Agenda {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    private OffsetDateTime dataHoraInicio;
    private OffsetDateTime dataHoraFim;
    @Enumerated(EnumType.STRING)
    private StatusConsulta statusConsulta;

    @ManyToOne
    @JoinColumn(name = "profissionalId")
    private Profissional profissionalId;

    public static final Set<LocalDate> FERIADOS = Set.of(
            LocalDate.of(2026, 1, 1),   // Confraternização Universal
            LocalDate.of(2026, 4, 3),   // Sexta-feira Santa (Paixão de Cristo)
            LocalDate.of(2026, 4, 21),  // Tiradentes
            LocalDate.of(2026, 5, 1),   // Dia do Trabalhador
            LocalDate.of(2026, 9, 7),   // Independência do Brasil
            LocalDate.of(2026, 10, 12), // Nossa Senhora Aparecida
            LocalDate.of(2026, 11, 2),  // Finados
            LocalDate.of(2026, 11, 15), // Proclamação da República
            LocalDate.of(2026, 11, 20), // Dia Nacional de Zumbi e da Consciência Negra
            LocalDate.of(2026, 12, 25),
            LocalDate.of(2027, 1, 1),
            LocalDate.of(2027, 3, 26),
            LocalDate.of(2027, 4, 21),
            LocalDate.of(2027, 5, 1),
            LocalDate.of(2027, 9, 7),
            LocalDate.of(2027, 10, 12),
            LocalDate.of(2027, 11, 2),
            LocalDate.of(2027, 11, 15),
            LocalDate.of(2027, 11, 20),
            LocalDate.of(2027, 12, 25)
    );


    public Agenda(OffsetDateTime dataAgendamento, Agendamento agendamento, Profissional profissional){
        setStatusConsulta(StatusConsulta.AGENDADA);
        setProfissionalId(profissional);
        setDataHoraInicio(dataAgendamento);
        setDataHoraFim(dataAgendamento.plusMinutes(profissionalId.getDURACAO_CONSULTA()));
    }




}
