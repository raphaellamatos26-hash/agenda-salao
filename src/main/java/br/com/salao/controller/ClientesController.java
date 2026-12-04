package br.com.salao.controller;

import br.com.salao.model.Cliente;
import br.com.salao.service.ClienteService;
import br.com.salao.util.Formatos;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/** Tela de clientes: lista com busca e filtro, e cadastro (incluir, alterar, excluir). */
public class ClientesController implements ControladorFilho {
    private static final String FILTRO_TODAS = "Todas as clientes";
    private static final String FILTRO_RECOMPENSA = "Com recompensa liberada";

    private final ClienteService service = new ClienteService();
    private final ObservableList<Cliente> todas = FXCollections.observableArrayList();
    private final FilteredList<Cliente> filtradas = new FilteredList<>(todas, c -> true);
    private PrincipalController principal;

    @FXML private TextField txtBusca;
    @FXML private ComboBox<String> cmbFiltro;
    @FXML private TableView<Cliente> tabela;
    @FXML private TableColumn<Cliente, String> colNome, colTelefone, colFidelidade;
    @FXML private TableColumn<Cliente, Integer> colPontos;
    @FXML private Label lblTotal, lblModo, lblStatus;
    @FXML private TextField txtNome, txtTelefone;

    @Override
    public void setPrincipal(PrincipalController principal) { this.principal = principal; }

    @FXML
    private void initialize() {
        colNome.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNome()));
        colTelefone.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getTelefone()));
        colPontos.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getPontos()));
        colFidelidade.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getSituacaoFidelidade()));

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

        // Telefone: só números, espaço, parênteses e traço.
        txtTelefone.setTextFormatter(new TextFormatter<String>(
                c -> c.getControlNewText().matches("[\\d ()\\-+]{0,20}") ? c : null));

        cmbFiltro.getItems().addAll(FILTRO_TODAS, FILTRO_RECOMPENSA);
        cmbFiltro.setValue(FILTRO_TODAS);
        txtBusca.textProperty().addListener((obs, antigo, novo) -> aplicarFiltro());
        cmbFiltro.valueProperty().addListener((obs, antigo, novo) -> aplicarFiltro());
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, nova) -> preencher(nova));
        recarregar();
        txtNome.requestFocus();
    }

    private void aplicarFiltro() {
        String termo = Formatos.normalizar(txtBusca.getText().trim());
        String digitos = Formatos.digitos(txtBusca.getText());
        boolean soRecompensa = FILTRO_RECOMPENSA.equals(cmbFiltro.getValue());
        filtradas.setPredicate(c -> (Formatos.normalizar(c.getNome()).contains(termo)
                || (!digitos.isEmpty() && Formatos.digitos(c.getTelefone()).contains(digitos)))
                && (!soRecompensa || c.temRecompensaDisponivel()));
        lblTotal.setText(filtradas.size() + " de " + todas.size() + " cliente(s)");
    }

    private void recarregar() {
        try {
            todas.setAll(service.listar());
            aplicarFiltro();
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    private void preencher(Cliente c) {
        if (c == null) return;
        lblModo.setText("Editando: " + c.getNome());
        txtNome.setText(c.getNome());
        txtTelefone.setText(c.getTelefone());
        lblStatus.setText(c.getPontos() + " ponto(s). " + c.getSituacaoFidelidade());
    }

    @FXML
    private void novo() {
        tabela.getSelectionModel().clearSelection();
        lblModo.setText("Nova cliente");
        txtNome.clear();
        txtTelefone.clear();
        lblStatus.setText("");
        txtNome.requestFocus();
    }

    @FXML
    private void salvar() {
        try {
            Cliente selecionada = tabela.getSelectionModel().getSelectedItem();
            Cliente salva = service.salvar(selecionada == null ? null : selecionada.getId(),
                    txtNome.getText(), txtTelefone.getText());
            recarregar();
            selecionar(salva.getId());
            lblStatus.setText("Cliente salva: " + salva.getNome() + ".");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void excluir() {
        Cliente c = selecionada();
        if (c == null) return;
        if (!Alertas.confirmar("Excluir " + c.getNome() + "?\n\nOs agendamentos e os pontos dela também serão apagados.")) return;
        try {
            service.excluir(c.getId());
            recarregar();
            novo();
            lblStatus.setText("Cliente excluída.");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML private void agendar() { Cliente c = selecionada(); if (c != null) principal.agendarPara(c); }
    @FXML private void verHistorico() { Cliente c = selecionada(); if (c != null) principal.abrirHistoricoDe(c); }
    @FXML private void verPontos() { Cliente c = selecionada(); if (c != null) principal.abrirFidelidadeDe(c); }

    private Cliente selecionada() {
        Cliente c = tabela.getSelectionModel().getSelectedItem();
        if (c == null) Alertas.aviso("Clique em uma cliente da lista primeiro.");
        return c;
    }

    private void selecionar(Long id) {
        todas.stream().filter(c -> c.getId().equals(id)).findFirst()
                .ifPresent(c -> {
                    tabela.getSelectionModel().select(c);
                    tabela.scrollTo(c);
                });
    }
}
