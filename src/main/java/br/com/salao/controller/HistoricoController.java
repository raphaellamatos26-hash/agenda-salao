package br.com.salao.controller;

import br.com.salao.model.Agendamento;
import br.com.salao.model.Cliente;
import br.com.salao.model.MovimentoFidelidade;
import br.com.salao.model.StatusAgendamento;
import br.com.salao.service.AgendamentoService;
import br.com.salao.service.ClienteService;
import br.com.salao.service.RelatorioService;
import br.com.salao.service.RelatorioService.ServicoRealizado;
import br.com.salao.util.Celulas;
import br.com.salao.util.Formatos;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Histórico de uma cliente: serviços realizados, agendamentos anteriores e pontos. */
public class HistoricoController implements ControladorFilho {
    private static final String TODOS = "Todos";
    private static final String ANTERIORES = "Anteriores";
    private static final String FUTUROS = "Marcados (futuros)";

    private final ClienteService clienteService = new ClienteService();
    private final AgendamentoService agendamentoService = new AgendamentoService();
    private final RelatorioService relatorioService = new RelatorioService();
    private List<Agendamento> agendamentos = new ArrayList<>();

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbFiltro;
    @FXML private Label lblPontos, lblSituacao, lblRealizados, lblRecompensas, lblGanhos, lblUltima, lblTelefone;
    @FXML private TableView<Agendamento> tabelaAgendamentos;
    @FXML private TableColumn<Agendamento, LocalDateTime> colData;
    @FXML private TableColumn<Agendamento, String> colServicos, colProfissional;
    @FXML private TableColumn<Agendamento, BigDecimal> colValor;
    @FXML private TableColumn<Agendamento, StatusAgendamento> colStatus;
    @FXML private TableView<ServicoRealizado> tabelaServicos;
    @FXML private TableColumn<ServicoRealizado, String> colServico;
    @FXML private TableColumn<ServicoRealizado, Long> colVezes;
    @FXML private TableColumn<ServicoRealizado, LocalDateTime> colUltimaVez;
    @FXML private TableView<MovimentoFidelidade> tabelaPontos;
    @FXML private TableColumn<MovimentoFidelidade, LocalDateTime> colPontoData;
    @FXML private TableColumn<MovimentoFidelidade, String> colPontoDescricao;
    @FXML private TableColumn<MovimentoFidelidade, Integer> colPontoValor;

    @Override
    public void setPrincipal(PrincipalController principal) { }

    @FXML
    private void initialize() {
        cmbCliente.setConverter(new StringConverter<>() {
            @Override public String toString(Cliente c) { return c == null ? "" : c.getNome() + "   " + c.getTelefone(); }
            @Override public Cliente fromString(String s) { return null; }
        });
        cmbCliente.valueProperty().addListener((o, a, n) -> carregar(n));

        colData.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getDataHora()));
        Formatos.formatarColuna(colData, Formatos.DATA_HORA);
        colServicos.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getDescricaoServicos()));
        colProfissional.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNomeProfissional()));
        colValor.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getValorTotal()));
        Formatos.formatarColuna(colValor, Formatos::moeda);
        colStatus.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getStatus()));
        Celulas.etiquetaStatus(colStatus);
        tabelaAgendamentos.setPlaceholder(new Label("Nenhum agendamento."));

        colServico.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().servico()));
        colVezes.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().vezes()));
        colUltimaVez.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().ultimaVez()));
        Formatos.formatarColuna(colUltimaVez, Formatos.DATA_CURTA);
        tabelaServicos.setPlaceholder(new Label("Nenhum serviço concluído."));

        colPontoData.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getDataHora()));
        Formatos.formatarColuna(colPontoData, Formatos.DATA_CURTA);
        colPontoDescricao.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getDescricao()));
        colPontoValor.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getValorPontos()));
        Formatos.formatarColuna(colPontoValor, v -> v > 0 ? "+" + v : String.valueOf(v));
        tabelaPontos.setPlaceholder(new Label("Nenhum ponto registrado."));

        cmbFiltro.getItems().addAll(TODOS, ANTERIORES, FUTUROS);
        cmbFiltro.setValue(TODOS);
        cmbFiltro.valueProperty().addListener((o, a, n) -> filtrarAgendamentos());

        try {
            cmbCliente.getItems().setAll(clienteService.listar());
        } catch (Exception e) {
            Alertas.erro(e);
        }
        carregar(null);
    }

    /** Chamado pela tela de clientes. */
    public void mostrar(Cliente cliente) {
        cmbCliente.getItems().stream().filter(c -> c.getId().equals(cliente.getId())).findFirst()
                .ifPresent(cmbCliente::setValue);
    }

    private void carregar(Cliente c) {
        if (c == null) {
            agendamentos = new ArrayList<>();
            tabelaAgendamentos.getItems().clear();
            tabelaServicos.getItems().clear();
            tabelaPontos.getItems().clear();
            lblPontos.setText("0");
            lblSituacao.setText("escolha uma cliente");
            lblRealizados.setText("0");
            lblRecompensas.setText("0");
            lblGanhos.setText("");
            lblUltima.setText("--");
            lblTelefone.setText("");
            return;
        }
        try {
            Cliente atual = clienteService.buscar(c.getId());
            agendamentos = agendamentoService.daCliente(c.getId());
            filtrarAgendamentos();
            tabelaServicos.getItems().setAll(relatorioService.servicosRealizadosPelaCliente(c.getId()));
            tabelaPontos.getItems().setAll(atual.getMovimentos());

            lblPontos.setText(String.valueOf(atual.getPontos()));
            lblSituacao.setText(atual.getSituacaoFidelidade());
            long concluidos = agendamentos.stream().filter(a -> a.getStatus() == StatusAgendamento.CONCLUIDO).count();
            lblRealizados.setText(String.valueOf(concluidos));
            lblRecompensas.setText(String.valueOf(atual.getRecompensasUsadas()));
            lblGanhos.setText(atual.getPontosGanhos() + " ponto(s) ganhos no total");
            agendamentos.stream().filter(a -> a.getStatus() == StatusAgendamento.CONCLUIDO)
                    .map(Agendamento::getDataHora).max(LocalDateTime::compareTo)
                    .ifPresentOrElse(d -> lblUltima.setText(Formatos.DATA_CURTA.format(d)), () -> lblUltima.setText("--"));
            lblTelefone.setText(atual.getTelefone());
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    private void filtrarAgendamentos() {
        LocalDateTime agora = LocalDateTime.now();
        String filtro = cmbFiltro.getValue();
        tabelaAgendamentos.getItems().setAll(agendamentos.stream().filter(a -> switch (filtro) {
            case ANTERIORES -> a.getDataHora().isBefore(agora);
            case FUTUROS -> !a.getDataHora().isBefore(agora);
            default -> true;
        }).toList());
    }
}
