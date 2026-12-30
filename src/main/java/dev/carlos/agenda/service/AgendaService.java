package dev.carlos.agenda.service;

import dev.carlos.agenda.model.dto.Agendamento;
import dev.carlos.agenda.model.dto.DataHoraAgendamento;
import dev.carlos.agenda.model.dto.Intervalo;
import dev.carlos.agenda.model.entities.Agenda;
import dev.carlos.agenda.model.entities.Profissional;
import dev.carlos.agenda.model.entities.enums.StatusConsulta;
import dev.carlos.agenda.model.exceptions.*;
import dev.carlos.agenda.repositories.AgendaRepository;
import dev.carlos.agenda.repositories.ProfissionalRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AgendaService {

    @Autowired
    AgendaRepository agendaRepository;
    @Autowired
    ProfissionalRepository profissionalRepository;
    private final long DURACAO_CONSULTA = 30;
    private final int HORIZONTE = 60;
    private final int ANTECEDENCIA = 120;

    private final ZoneId FUSOSP = ZoneId.of("America/Sao_Paulo");

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    List<Intervalo> turno = List.of(new Intervalo(LocalTime.of(8, 0), LocalTime.of(12, 0))
            , new Intervalo(LocalTime.of(14, 0), LocalTime.of(18, 0)));

    private final Map<DayOfWeek, List<Intervalo>> horarios = Map.of(
            DayOfWeek.MONDAY, turno,
            DayOfWeek.TUESDAY, turno,
            DayOfWeek.WEDNESDAY, turno,
            DayOfWeek.THURSDAY, turno,
            DayOfWeek.FRIDAY, turno
    );


    public void agendamento(Agendamento agendamento){
        String dataHora = agendamento.data() + " " + agendamento.hora();
        OffsetDateTime dataAgendamento = converterDataHora(dataHora);

        ZonedDateTime dataHoraValidacao = dataAgendamento.atZoneSameInstant(FUSOSP);

        Profissional profissional = profissionalRepository.findByNome(agendamento.nomeMedico());
        if (profissional == null){throw new ProfissionalInexistenteException();}


        List<LocalTime> horariosLivres = horariosLivres(dataHora);

        if (dataHoraValidacao.toLocalDate().isAfter(profissional.getFerias().from()) && dataHoraValidacao.toLocalDate().isBefore(profissional.getFerias().to())){throw new ProfissionalFeriasException();}
        if (!horariosLivres.contains(dataHoraValidacao.toLocalTime())){throw new HorarioIndisponivelException();}

        Agenda agenda = new Agenda(dataAgendamento, agendamento, profissional);
        if (agenda.getFERIADOS().contains(dataAgendamento.toLocalDate())){throw new AgendarEmFeriadoException();}

        agendaRepository.save(agenda);
    }

    public void cancelarAgendamento(Long id){
        Agenda agenda = agendaRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Consulta não existe"));
        agenda.setStatusConsulta(StatusConsulta.CANCELADA);
        agendaRepository.save(agenda);
    }


    public List<LocalTime> horariosLivres(String dataInput){
        OffsetDateTime dataAgendamento = converterDataHora(dataInput);

        List<Intervalo> dia = horarios.get(dataAgendamento.getDayOfWeek());

        ZonedDateTime dataHoraValidacao = dataAgendamento.atZoneSameInstant(FUSOSP);

        if (dataHoraValidacao.toLocalTime().isBefore(dia.getFirst().inicio()) || dataHoraValidacao.toLocalTime().isAfter(dia.getFirst().fim())){return null;}
        if (!horarios.containsKey(dataHoraValidacao.getDayOfWeek())){throw new FinalDeSemanaException();}
        if (dataAgendamento.toLocalDate().isAfter(OffsetDateTime.now().toLocalDate().plusDays(DURACAO_CONSULTA))){throw new AgendamentoDistanteException();}
        if (dataAgendamento.isBefore(OffsetDateTime.now(FUSOSP).minusMinutes(ANTECEDENCIA))){throw new AntecedenciaExecption();}

        List<LocalTime> horariosDisponiveis = new ArrayList<>();
        List<DataHoraAgendamento> horarioIndisponivel = indisponivel(dataAgendamento);

        for (Intervalo intervalo : dia){
            LocalTime slotAtual = intervalo.inicio();

            while (!slotAtual.plusMinutes(DURACAO_CONSULTA).isAfter(intervalo.fim())){

                LocalTime fimSlot = slotAtual.plusMinutes(DURACAO_CONSULTA);

                if (!temConflito(slotAtual, fimSlot, horarioIndisponivel)){
                    horariosDisponiveis.add(slotAtual);
                }
                slotAtual = fimSlot;
            }
        }


        return horariosDisponiveis;
    }


    public List<DataHoraAgendamento> indisponivel(OffsetDateTime dataAgendamento){

        LocalDate diaFusoSp = dataAgendamento.atZoneSameInstant(FUSOSP).toLocalDate();

        OffsetDateTime inicio = diaFusoSp.atStartOfDay(FUSOSP)
                .toOffsetDateTime()
                .withOffsetSameInstant(ZoneOffset.UTC);

        OffsetDateTime fim = diaFusoSp.plusDays(1).atStartOfDay(FUSOSP)
                .toOffsetDateTime()
                .withOffsetSameInstant(ZoneOffset.UTC);

        return agendaRepository.horariosDoDia(inicio, fim)
                .stream()
                .map(agenda -> {
                    ZonedDateTime inicioSp = agenda.getDataHoraInicio().atZoneSameInstant(FUSOSP);
                    ZonedDateTime fimSp = agenda.getDataHoraFim().atZoneSameInstant(FUSOSP);
                return new DataHoraAgendamento(inicioSp.toLocalDate(), inicioSp.toLocalTime(), fimSp.toLocalTime());})
                .toList();
    }

    public boolean temConflito(LocalTime inicio, LocalTime fim, List<DataHoraAgendamento> horariosOcupados){
        for (DataHoraAgendamento agendamento : horariosOcupados){
            boolean conflito = inicio.isBefore(agendamento.fim()) && fim.isAfter(agendamento.inicio());
            if (conflito){
                return true;
            }
        }
        return false;
    }

    public OffsetDateTime converterDataHora(String input){
        LocalDateTime dataRecebida = LocalDateTime.parse(input, formatter);

        OffsetDateTime dataAgendamento = dataRecebida
                .atZone(FUSOSP)
                .toOffsetDateTime()
                .withOffsetSameInstant(ZoneOffset.UTC);
        return dataAgendamento;
    }


}
