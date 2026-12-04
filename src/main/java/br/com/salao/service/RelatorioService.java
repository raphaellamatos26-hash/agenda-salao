package br.com.salao.service;

import br.com.salao.dao.JpaUtil;
import br.com.salao.dao.RelatorioDao;
import br.com.salao.model.StatusAgendamento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class RelatorioService {
    public record ServicoRealizado(String servico, long vezes, LocalDateTime ultimaVez) { }

    public List<ServicoRealizado> servicosRealizadosPelaCliente(Long clienteId) {
        return JpaUtil.consultar(em -> new RelatorioDao(em).servicosRealizadosPelaCliente(clienteId).stream()
                .map(l -> new ServicoRealizado((String) l[0], ((Number) l[1]).longValue(), (LocalDateTime) l[2]))
                .toList());
    }

    /** Quantidade de agendamentos do dia em cada situação (as que não aparecem valem 0). */
    public Map<StatusAgendamento, Long> resumoDoDia(LocalDate dia) {
        Map<StatusAgendamento, Long> resumo = new EnumMap<>(StatusAgendamento.class);
        for (StatusAgendamento s : StatusAgendamento.values()) resumo.put(s, 0L);
        JpaUtil.consultar(em -> new RelatorioDao(em)
                .resumoPorStatus(dia.atStartOfDay(), dia.plusDays(1).atStartOfDay()))
                .forEach(l -> resumo.put((StatusAgendamento) l[0], ((Number) l[1]).longValue()));
        return resumo;
    }
}
