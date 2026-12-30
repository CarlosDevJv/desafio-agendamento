package dev.carlos.agenda.service;

import dev.carlos.agenda.model.dto.Agendamento;
import dev.carlos.agenda.model.dto.DataHoraAgendamento;
import dev.carlos.agenda.model.dto.Intervalo;
import dev.carlos.agenda.model.entities.Agenda;
import dev.carlos.agenda.model.entities.Profissional;
import dev.carlos.agenda.model.exceptions.*;
import dev.carlos.agenda.repositories.AgendaRepository;
import dev.carlos.agenda.repositories.ProfissionalRepository;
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
        Agenda agenda = new Agenda();

        Profissional profissional = profissionalRepository.findByNome(agendamento.nomeMedico());
        if (profissional == null){throw new ProfissionalInexistenteException();}

        OffsetDateTime dataAgendamento = converterDataHora(dataHora);

        List<LocalTime> horariosLivres = horariosLivres(dataHora);
        System.out.println(horariosLivres.toString());
        if (dataAgendamento.toLocalDate().isAfter(profissional.getFerias().from()) && dataAgendamento.toLocalDate().isBefore(profissional.getFerias().to())){throw new ProfissionalFeriasException();}
        if (!horariosLivres.contains(dataAgendamento.toLocalTime())){throw new HorarioIndisponivelException();}
        if (agenda.getFERIADOS().contains(dataAgendamento.toLocalDate())){throw new AgendarEmFeriado();}

        agenda.setDataHoraInicio(dataAgendamento);
        agenda.setDataHoraFim(dataAgendamento.plusMinutes(DURACAO_CONSULTA));
        agenda.setProfissionalId(profissionalRepository.findByNome(agendamento.nomeMedico()));
        agendaRepository.save(agenda);
    }


    public List<LocalTime> horariosLivres(String dataInput){
        OffsetDateTime dataAgendamento = converterDataHora(dataInput);

        List<Intervalo> dia = horarios.get(dataAgendamento.getDayOfWeek());

        if (!horarios.containsKey(dataAgendamento.getDayOfWeek())){return null;}
        if (dataAgendamento.isAfter(OffsetDateTime.now().plusDays(HORIZONTE))){throw new AgendamentoDistante();}
        if (dataAgendamento.isBefore(OffsetDateTime.now().minusMinutes(ANTECEDENCIA))){throw new AntecedenciaExecption();}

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

        OffsetDateTime inicio = dataAgendamento.toLocalDate().atStartOfDay(FUSOSP)
                .toOffsetDateTime()
                .withOffsetSameInstant(ZoneOffset.UTC);

        OffsetDateTime fim = dataAgendamento.plusDays(1).toLocalDate().atStartOfDay(FUSOSP)
                .toOffsetDateTime()
                .withOffsetSameInstant(ZoneOffset.UTC);

        return agendaRepository.horariosDoDia(inicio, fim)
                .stream()
                .map(agenda -> new DataHoraAgendamento(agenda.getDataHoraInicio().toLocalDate(), agenda.getDataHoraInicio().toLocalTime(), agenda.getDataHoraFim().toLocalTime()))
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
