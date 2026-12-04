package br.com.salao.controller;

import br.com.salao.model.Cliente;
import br.com.salao.model.MovimentoFidelidade;
import br.com.salao.model.Servico;
import br.com.salao.service.ClienteService;
import br.com.salao.service.FidelidadeService;
import br.com.salao.service.ServicoService;
import br.com.salao.util.Formatos;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDateTime;

/**
 * Programa de fidelidade: a responsável registra 1 ponto por serviço e, com 10 pontos,
 * registra o uso da recompensa. Mostra os pontos de cada cliente e o histórico de registros.
 */
public class FidelidadeController implements ControladorFilho {
    private static final String FILTRO_TODAS = "Todas as clientes";
    private static final String FILTRO_LIBERADA = "Com recompensa liberada";
    private static final String FILTRO_QUASE = "Faltando 3 pontos ou menos";

    private final ClienteService clienteService = new ClienteService();
    private final FidelidadeService service = new FidelidadeService();
    private final ObservableList<Cliente> todas = FXCollections.observableArrayList();
    private final FilteredList<Cliente> filtradas = new FilteredList<>(todas, c -> true);

    @FXML private Label lblRegra, lblCliente, lblPontos, lblDe, lblSituacao;
    @FXML private TextField txtBusca;
    @FXML private ComboBox<String> cmbFiltro, cmbServico;
    @FXML private TableView<Cliente> tabela;
    @FXML private TableColumn<Cliente, String> colNome, colSituacao;
    @FXML private TableColumn<Cliente, Integer> colPontos;
    @FXML private TableColumn<Cliente, Cliente> colProgresso;
    @FXML private ProgressBar barra;
    @FXML private Button btnPonto, btnRecompensa;
    @FXML private TableView<MovimentoFidelidade> tabelaRegistros;
    @FXML private TableColumn<MovimentoFidelidade, LocalDateTime> colRegData;
    @FXML private TableColumn<MovimentoFidelidade, String> colRegDescricao;
    @FXML private TableColumn<MovimentoFidelidade, Integer> colRegPontos;

    @Override
    public void setPrincipal(PrincipalController principal) { }

    @FXML
    private void initialize() {
        lblRegra.setText("Cada serviço vale 1 ponto, registrado por você. Com "
                + Cliente.PONTOS_PARA_RECOMPENSA + " pontos a cliente ganha 1 serviço grátis.");

        colNome.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNome()));
        colPontos.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getPontos()));
        colSituacao.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getSituacaoFidelidade()));
        colProgresso.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue()));
        colProgresso.setSortable(false);
        colProgresso.setCellFactory(c -> new TableCell<>() {
            private final ProgressBar progresso = new ProgressBar();
            { progresso.setMaxWidth(Double.MAX_VALUE); progresso.getStyleClass().add("barra-pontos"); }
            @Override protected void updateItem(Cliente cliente, boolean vazio) {
                super.updateItem(cliente, vazio);
                if (vazio || cliente == null) { setGraphic(null); return; }
                progresso.setProgress(progressoDe(cliente));
                setGraphic(progresso);
            }
        });

        SortedList<Cliente> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenadas);
        tabela.setPlaceholder(new Label("Nenhuma cliente encontrada."));
        tabela.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(Cliente c, boolean vazio) {
                super.updateItem(c, vazio);
                getStyleClass().remove("linha-recompensa");
                if (!vazio && c != null && c.temRecompensaDisponivel()) getStyleClass().add("linha-recompensa");
            }
        });
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, n) -> mostrar(n));

        colRegData.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getDataHora()));
        Formatos.formatarColuna(colRegData, Formatos.DATA_CURTA);
        colRegDescricao.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getDescricao()));
        colRegPontos.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getValorPontos()));
        Formatos.formatarColuna(colRegPontos, v -> v > 0 ? "+" + v : String.valueOf(v));
        tabelaRegistros.setPlaceholder(new Label("Nenhum registro ainda."));

        cmbFiltro.getItems().addAll(FILTRO_TODAS, FILTRO_LIBERADA, FILTRO_QUASE);
        cmbFiltro.setValue(FILTRO_TODAS);
        txtBusca.textProperty().addListener((o, a, n) -> aplicarFiltro());
        cmbFiltro.valueProperty().addListener((o, a, n) -> aplicarFiltro());

        try {
            cmbServico.getItems().setAll(new ServicoService().listar().stream().map(Servico::getNome).toList());
        } catch (Exception e) {
            Alertas.erro(e);
        }
        recarregar(null);
    }

    private static double progressoDe(Cliente c) {
        if (c.temRecompensaDisponivel()) return 1.0;
        return (double) (c.getPontos() % Cliente.PONTOS_PARA_RECOMPENSA) / Cliente.PONTOS_PARA_RECOMPENSA;
    }

    private void aplicarFiltro() {
        String termo = Formatos.normalizar(txtBusca.getText().trim());
        String filtro = cmbFiltro.getValue();
        filtradas.setPredicate(c -> Formatos.normalizar(c.getNome()).contains(termo)
                && switch (filtro) {
                    case FILTRO_LIBERADA -> c.temRecompensaDisponivel();
                    case FILTRO_QUASE -> !c.temRecompensaDisponivel() && c.pontosQueFaltam() <= 3;
                    default -> true;
                });
    }

    private void recarregar(Long manterSelecionada) {
        try {
            todas.setAll(clienteService.listar());
            aplicarFiltro();
            if (manterSelecionada != null) selecionar(manterSelecionada);
            else mostrar(null);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    /** Chamado pela tela de clientes. */
    public void selecionar(Long clienteId) {
        todas.stream().filter(c -> c.getId().equals(clienteId)).findFirst().ifPresent(c -> {
            tabela.getSelectionModel().select(c);
            tabela.scrollTo(c);
        });
    }

    private void mostrar(Cliente c) {
        boolean tem = c != null;
        btnPonto.setDisable(!tem);
        btnRecompensa.setDisable(!tem || !c.temRecompensaDisponivel());
        if (!tem) {
            lblCliente.setText("Escolha uma cliente na lista");
            lblPontos.setText("0");
            lblDe.setText("pontos");
            barra.setProgress(0);
            lblSituacao.setText("");
            tabelaRegistros.getItems().clear();
            return;
        }
        lblCliente.setText(c.getNome());
        lblPontos.setText(String.valueOf(c.getPontos()));
        lblDe.setText(c.getPontos() == 1 ? "ponto" : "pontos");
        barra.setProgress(progressoDe(c));
        lblSituacao.setText(c.getSituacaoFidelidade() + ". Já ganhou " + c.getPontosGanhos()
                + " ponto(s) e usou " + c.getRecompensasUsadas() + " recompensa(s).");
        tabelaRegistros.getItems().setAll(c.getMovimentos());
    }

    @FXML
    private void registrarPonto() {
        Cliente c = tabela.getSelectionModel().getSelectedItem();
        if (c == null) return;
        try {
            Cliente atualizada = service.registrarPonto(c.getId(), cmbServico.getEditor().getText());
            cmbServico.setValue(null);
            cmbServico.getEditor().clear();
            recarregar(c.getId());
            if (atualizada.temRecompensaDisponivel() && !c.temRecompensaDisponivel())
                Alertas.info("Recompensa liberada", c.getNome() + " completou "
                        + Cliente.PONTOS_PARA_RECOMPENSA + " pontos e ganhou 1 serviço grátis!");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void usarRecompensa() {
        Cliente c = tabela.getSelectionModel().getSelectedItem();
        if (c == null) return;
        if (!Alertas.confirmar("Registrar que " + c.getNome() + " usou a recompensa agora?\n\n"
                + "Serão descontados " + Cliente.PONTOS_PARA_RECOMPENSA + " pontos.")) return;
        try {
            String servico = cmbServico.getEditor().getText();
            service.usarRecompensa(c.getId(), servico == null || servico.isBlank() ? null : servico + " grátis");
            cmbServico.setValue(null);
            cmbServico.getEditor().clear();
            recarregar(c.getId());
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void apagarRegistro() {
        Cliente c = tabela.getSelectionModel().getSelectedItem();
        MovimentoFidelidade m = tabelaRegistros.getSelectionModel().getSelectedItem();
        if (c == null || m == null) {
            Alertas.aviso("Clique em um registro na lista \"Registros da cliente\".");
            return;
        }
        if (!Alertas.confirmar("Apagar o registro \"" + m.getTipo() + ": " + m.getDescricao() + "\" de "
                + Formatos.dataHora(m.getDataHora()) + "?")) return;
        try {
            service.excluirRegistro(m.getId());
            recarregar(c.getId());
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }
}
