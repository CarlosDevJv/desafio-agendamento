package dev.carlos.agenda.model.entities;

import dev.carlos.agenda.model.dto.Intervalo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
@AllArgsConstructor @Setter @Getter @NoArgsConstructor
@Entity
@Table(name = "profissional")
public class Profissional {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    private OffsetDateTime dataAgendamento;

    private final long DURACAO_CONSULTA = 30;

    @OneToMany(mappedBy = "profissionalId")
    private Set<Agenda> agendaSet = new HashSet<>();



}
