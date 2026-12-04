package br.com.salao.controller;

import br.com.salao.model.Agendamento;
import br.com.salao.model.Cliente;
import br.com.salao.model.Profissional;
import br.com.salao.model.Servico;
import br.com.salao.model.StatusAgendamento;
import br.com.salao.service.AgendamentoService;
import br.com.salao.service.ClienteService;
import br.com.salao.service.FidelidadeService;
import br.com.salao.service.ProfissionalService;
import br.com.salao.service.ServicoService;
import br.com.salao.util.Celulas;
import br.com.salao.util.Formatos;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Tela de agendamentos: marcar horário, listar com busca e filtros, concluir, cancelar e excluir. */
public class AgendamentosController implements ControladorFilho {
    private static final String PERIODO_HOJE = "Hoje";
    private static final String PERIODO_PROXIMOS = "Hoje e próximos";
    private static final String PERIODO_ANTERIORES = "Anteriores";
    private static final String PERIODO_TODOS = "Todos";
    private static final String SITUACAO_TODAS = "Todas as situações";
    private static final String PROFISSIONAL_TODAS = "Todas as profissionais";

    private final AgendamentoService service = new AgendamentoService();
    private final ClienteService clienteService = new ClienteService();
    private final ServicoService servicoService = new ServicoService();
    private final ProfissionalService profissionalService = new ProfissionalService();
    private final FidelidadeService fidelidade = new FidelidadeService();

    private final ObservableList<Agendamento> todos = FXCollections.observableArrayList();
    private final FilteredList<Agendamento> filtrados = new FilteredList<>(todos, a -> true);
    private final Map<Long, BooleanProperty> servicosMarcados = new LinkedHashMap<>();
    private Agendamento emEdicao;

    @FXML private TextField txtBusca;
    @FXML private ComboBox<String> cmbPeriodo;
    @FXML private ComboBox<Object> cmbSituacao, cmbFiltroProfissional;
    @FXML private TableView<Agendamento> tabela;
    @FXML private TableColumn<Agendamento, LocalDateTime> colData, colHora;
    @FXML private TableColumn<Agendamento, String> colCliente, colProfissional, colServicos;
    @FXML private TableColumn<Agendamento, BigDecimal> colValor;
    @FXML private TableColumn<Agendamento, StatusAgendamento> colStatus;
    @FXML private Label lblTotal, lblModo, lblValor, lblStatus;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<Profissional> cmbProfissional;
    @FXML private ListView<Servico> listaServicos;
    @FXML private DatePicker dpData;
    @FXML private ComboBox<String> cmbHora;
    @FXML private TextArea txtObservacao;

    @Override
    public void setPrincipal(PrincipalController principal) { }

    @FXML
    private void initialize() {
        configurarTabela();
        configurarFormulario();
        recarregar();
        novo();
    }

    private void configurarTabela() {
        colData.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getDataHora()));
        Formatos.formatarColuna(colData, dh -> Formatos.diaCurto(dh.toLocalDate()));
        colHora.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getDataHora()));
        Formatos.formatarColuna(colHora, Formatos.HORA);
        colCliente.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCliente().getNome()));
        colProfissional.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNomeProfissional()));
        colServicos.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getDescricaoServicos()));
        colValor.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getValorTotal()));
        Formatos.formatarColuna(colValor, Formatos::moeda);
        colStatus.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getStatus()));
        Celulas.etiquetaStatus(colStatus);

        SortedList<Agendamento> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenados);
        tabela.setPlaceholder(new Label("Nenhum agendamento encontrado."));
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) editar(novo);
        });

        cmbPeriodo.getItems().addAll(PERIODO_HOJE, PERIODO_PROXIMOS, PERIODO_ANTERIORES, PERIODO_TODOS);
        cmbPeriodo.setValue(PERIODO_PROXIMOS);
        cmbSituacao.getItems().add(SITUACAO_TODAS);
        cmbSituacao.getItems().addAll((Object[]) StatusAgendamento.values());
        cmbSituacao.setValue(SITUACAO_TODAS);
        txtBusca.textProperty().addListener((o, a, n) -> aplicarFiltro());
        cmbPeriodo.valueProperty().addListener((o, a, n) -> aplicarFiltro());
        cmbSituacao.valueProperty().addListener((o, a, n) -> aplicarFiltro());
        cmbFiltroProfissional.getItems().add(PROFISSIONAL_TODAS);
        cmbFiltroProfissional.setValue(PROFISSIONAL_TODAS);
        cmbFiltroProfissional.valueProperty().addListener((o, a, n) -> aplicarFiltro());
    }

    private void configurarFormulario() {
        // Cliente: pode escolher na lista ou digitar o nome.
        cmbCliente.setConverter(new StringConverter<>() {
            @Override public String toString(Cliente c) { return c == null ? "" : c.getNome(); }
            @Override public Cliente fromString(String texto) { return procurarCliente(texto); }
        });
        cmbCliente.setCellFactory(l -> new ListCell<>() {
            @Override protected void updateItem(Cliente c, boolean vazio) {
                super.updateItem(c, vazio);
                setText(vazio || c == null ? null : c.getNome() + "   " + c.getTelefone());
            }
        });

        // Serviços com caixas de marcar (mais fácil do que segurar Ctrl para escolher vários).
        listaServicos.setCellFactory(CheckBoxListCell.forListView(this::marcado,
                new StringConverter<>() {
                    @Override public String toString(Servico s) { return s.getNome() + "  (" + Formatos.moeda(s.getPreco()) + ")"; }
                    @Override public Servico fromString(String t) { return null; }
                }));

        Formatos.configurarDatePicker(dpData);
        for (LocalTime h = LocalTime.of(7, 0); !h.isAfter(LocalTime.of(21, 0)); h = h.plusMinutes(30))
            cmbHora.getItems().add(Formatos.HORA.format(h));
        txtObservacao.setTextFormatter(new TextFormatter<String>(c -> c.getControlNewText().length() <= 200 ? c : null));

        try {
            cmbCliente.getItems().setAll(clienteService.listar());
            listaServicos.getItems().setAll(servicoService.listar());
            List<Profissional> profissionais = profissionalService.listar();
            cmbProfissional.getItems().setAll(profissionais);
            cmbFiltroProfissional.getItems().addAll(profissionais);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    private Cliente procurarCliente(String texto) {
        if (texto == null || texto.isBlank()) return null;
        Cliente atual = cmbCliente.getValue();
        if (atual != null && atual.getNome().equalsIgnoreCase(texto.trim())) return atual;
        String procurado = Formatos.normalizar(texto.trim());
        return cmbCliente.getItems().stream()
                .filter(c -> Formatos.normalizar(c.getNome()).equals(procurado))
                .findFirst().orElse(null);
    }

    private void aplicarFiltro() {
        String termo = Formatos.normalizar(txtBusca.getText().trim());
        String periodo = cmbPeriodo.getValue();
        Object situacao = cmbSituacao.getValue();
        Object profissional = cmbFiltroProfissional.getValue();
        LocalDate hoje = LocalDate.now();

        // Hoje e próximos: do mais cedo para o mais tarde. Anteriores e todos: do mais recente para o mais antigo.
        Comparator<Agendamento> porHorario = Comparator.comparing(Agendamento::getDataHora);
        FXCollections.sort(todos, PERIODO_HOJE.equals(periodo) || PERIODO_PROXIMOS.equals(periodo)
                ? porHorario : porHorario.reversed());

        filtrados.setPredicate(a -> {
            LocalDate dia = a.getDataHora().toLocalDate();
            boolean noPeriodo = switch (periodo) {
                case PERIODO_HOJE -> dia.equals(hoje);
                case PERIODO_PROXIMOS -> !dia.isBefore(hoje);
                case PERIODO_ANTERIORES -> dia.isBefore(hoje);
                default -> true;
            };
            boolean naSituacao = !(situacao instanceof StatusAgendamento s) || a.getStatus() == s;
            boolean daProfissional = !(profissional instanceof Profissional p)
                    || (a.getProfissional() != null && a.getProfissional().getId().equals(p.getId()));
            return noPeriodo && naSituacao && daProfissional && Formatos.normalizar(a.getCliente().getNome()).contains(termo);
        });
        lblTotal.setText(filtrados.size() + " agendamento(s) na lista");
    }

    private void recarregar() {
        try {
            todos.setAll(service.listar());
            aplicarFiltro();
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    /** Chamado pela tela de clientes: formulário novo já com a cliente escolhida. */
    public void novoPara(Cliente cliente) {
        novo();
        cmbCliente.getItems().stream().filter(c -> c.getId().equals(cliente.getId())).findFirst()
                .ifPresent(cmbCliente::setValue);
        listaServicos.requestFocus();
    }

    @FXML
    private void novo() {
        emEdicao = null;
        tabela.getSelectionModel().clearSelection();
        lblModo.setText("Novo agendamento");
        cmbCliente.setValue(null);
        cmbCliente.getEditor().clear();
        cmbProfissional.setValue(null);
        servicosMarcados.values().forEach(p -> p.set(false));
        dpData.setValue(LocalDate.now());
        cmbHora.setValue(null);
        cmbHora.getEditor().clear();
        txtObservacao.clear();
        lblStatus.setText("");
        atualizarValor();
    }

    private void editar(Agendamento a) {
        emEdicao = a;
        lblModo.setText("Editando agendamento");
        cmbCliente.getItems().stream().filter(c -> c.getId().equals(a.getCliente().getId())).findFirst()
                .ifPresentOrElse(cmbCliente::setValue, () -> cmbCliente.setValue(a.getCliente()));
        cmbProfissional.setValue(a.getProfissional() == null ? null : cmbProfissional.getItems().stream()
                .filter(p -> p.getId().equals(a.getProfissional().getId())).findFirst().orElse(null));
        servicosMarcados.values().forEach(p -> p.set(false));
        for (Servico s : a.getServicos()) marcado(s).set(true);
        dpData.setValue(a.getDataHora().toLocalDate());
        cmbHora.setValue(Formatos.HORA.format(a.getDataHora()));
        txtObservacao.setText(a.getObservacao() == null ? "" : a.getObservacao());
        lblStatus.setText("Situação: " + a.getStatus().getDescricao());
        listaServicos.refresh();
    }

    private BooleanProperty marcado(Servico s) {
        return servicosMarcados.computeIfAbsent(s.getId(), id -> {
            BooleanProperty p = new SimpleBooleanProperty(false);
            p.addListener((o, a, n) -> atualizarValor());
            return p;
        });
    }

    private List<Long> servicosEscolhidos() {
        return servicosMarcados.entrySet().stream().filter(e -> e.getValue().get()).map(Map.Entry::getKey).toList();
    }

    private void atualizarValor() {
        List<Long> ids = servicosEscolhidos();
        BigDecimal total = listaServicos.getItems().stream().filter(s -> ids.contains(s.getId()))
                .map(Servico::getPreco).reduce(BigDecimal.ZERO, BigDecimal::add);
        lblValor.setText(ids.isEmpty() ? "Nenhum serviço marcado" : "Valor dos serviços: " + Formatos.moeda(total));
    }

    @FXML
    private void salvar() {
        try {
            Cliente cliente = clienteDoFormulario();
            if (cliente == null) return;
            Profissional profissional = cmbProfissional.getValue();
            if (profissional == null) {
                Alertas.aviso(cmbProfissional.getItems().isEmpty()
                        ? "Cadastre primeiro quem atende no salão, na tela Profissionais."
                        : "Escolha a profissional que vai atender.");
                return;
            }
            String hora = cmbHora.getEditor().getText();
            LocalDateTime dataHora = service.montarDataHora(Formatos.lerData(dpData), hora, emEdicao == null);
            List<Long> servicos = servicosEscolhidos();
            Long id = emEdicao == null ? null : emEdicao.getId();

            List<String> avisos = service.conflitos(dataHora, profissional.getId(), cliente.getId(), id);
            if (!avisos.isEmpty() && !Alertas.confirmar("Choque de horário em " + Formatos.dataHora(dataHora) + ":\n\n"
                    + String.join("\n", avisos) + "\n\nMarcar mesmo assim?")) return;

            Agendamento salvo = service.salvar(id, cliente.getId(), profissional.getId(), dataHora, servicos,
                    txtObservacao.getText());
            String quando = Formatos.dataHora(salvo.getDataHora());
            recarregar();
            novo();
            lblStatus.setText("Agendamento salvo: " + cliente.getNome() + " com " + profissional.getNome() + ", " + quando + ".");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    /** Cliente escolhida ou digitada; se o nome é novo, oferece o cadastro rápido. */
    private Cliente clienteDoFormulario() {
        String texto = cmbCliente.getEditor().getText();
        Cliente cliente = procurarCliente(texto);
        if (cliente != null) return cliente;
        if (texto == null || texto.isBlank()) {
            Alertas.aviso("Escolha a cliente ou digite o nome dela.");
            return null;
        }
        Optional<Cliente> nova = Dialogos.cadastrarCliente(texto.trim());
        if (nova.isEmpty()) return null;
        cmbCliente.getItems().setAll(clienteService.listar());
        cmbCliente.getItems().stream().filter(c -> c.getId().equals(nova.get().getId())).findFirst()
                .ifPresent(cmbCliente::setValue);
        return nova.get();
    }

    @FXML
    private void concluir() {
        Agendamento a = selecionado();
        if (a == null) return;
        try {
            service.concluir(a.getId());
            oferecerPonto(fidelidade, a);
            recarregar();
            novo();
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    /**
     * Depois de concluir, pergunta se a responsável quer registrar o ponto (o registro continua manual).
     * Usado também pela tela inicial.
     */
    static void oferecerPonto(FidelidadeService fidelidade, Agendamento a) {
        String nome = a.getCliente().getNome();
        if (!Alertas.confirmar("Agendamento concluído!\n\nRegistrar 1 ponto de fidelidade para " + nome + "?")) return;
        Cliente atualizada = fidelidade.registrarPonto(a.getCliente().getId(), a.getDescricaoServicos());
        if (atualizada.temRecompensaDisponivel())
            Alertas.info("Recompensa liberada", nome + " tem " + atualizada.getPontos()
                    + " pontos e já pode usar a recompensa!\nRegistre o uso na tela Fidelidade.");
        else
            Alertas.info("Ponto registrado", nome + " agora tem " + atualizada.getPontos() + " ponto(s). "
                    + atualizada.getSituacaoFidelidade() + " para a recompensa.");
    }

    @FXML
    private void cancelar() {
        Agendamento a = selecionado();
        if (a == null) return;
        if (!Alertas.confirmar("Cancelar o horário de " + a.getCliente().getNome() + " em "
                + Formatos.dataHora(a.getDataHora()) + "?")) return;
        try {
            service.cancelar(a.getId());
            recarregar();
            novo();
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void reabrir() {
        Agendamento a = selecionado();
        if (a == null) return;
        try {
            service.reabrir(a.getId());
            recarregar();
            novo();
            lblStatus.setText("O agendamento voltou para \"Agendado\".");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void excluir() {
        Agendamento a = selecionado();
        if (a == null) return;
        if (!Alertas.confirmar("Excluir o agendamento de " + a.getCliente().getNome() + " em "
                + Formatos.dataHora(a.getDataHora()) + "?\nEsta ação não pode ser desfeita.")) return;
        try {
            service.excluir(a.getId());
            recarregar();
            novo();
            lblStatus.setText("Agendamento excluído.");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    private Agendamento selecionado() {
        Agendamento a = tabela.getSelectionModel().getSelectedItem();
        if (a == null) Alertas.aviso("Clique em um agendamento da lista primeiro.");
        return a;
    }
}
