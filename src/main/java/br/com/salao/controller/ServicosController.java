package br.com.salao.controller;

import br.com.salao.model.Servico;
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

import java.math.BigDecimal;

/** Tela de serviços do salão: incluir, alterar nome/preço e excluir. */
public class ServicosController implements ControladorFilho {
    private final ServicoService service = new ServicoService();
    private final ObservableList<Servico> todos = FXCollections.observableArrayList();
    private final FilteredList<Servico> filtrados = new FilteredList<>(todos, s -> true);

    @FXML private TextField txtBusca, txtNome, txtPreco;
    @FXML private TableView<Servico> tabela;
    @FXML private TableColumn<Servico, String> colNome;
    @FXML private TableColumn<Servico, BigDecimal> colPreco;
    @FXML private Label lblModo, lblStatus;

    @Override
    public void setPrincipal(PrincipalController principal) { }

    @FXML
    private void initialize() {
        colNome.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNome()));
        colPreco.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getPreco()));
        Formatos.formatarColuna(colPreco, Formatos::moeda);
        SortedList<Servico> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenados);
        tabela.setPlaceholder(new Label("Nenhum serviço cadastrado."));
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, s) -> {
            if (s == null) return;
            lblModo.setText("Editando: " + s.getNome());
            txtNome.setText(s.getNome());
            txtPreco.setText(s.getPreco().toPlainString().replace('.', ','));
        });
        txtPreco.setTextFormatter(new TextFormatter<String>(
                c -> c.getControlNewText().matches("[\\d.,R$ ]{0,12}") ? c : null));
        txtBusca.textProperty().addListener((o, a, n) -> {
            String termo = Formatos.normalizar(n.trim());
            filtrados.setPredicate(s -> Formatos.normalizar(s.getNome()).contains(termo));
        });
        recarregar();
    }

    private void recarregar() {
        try {
            todos.setAll(service.listar());
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void novo() {
        tabela.getSelectionModel().clearSelection();
        lblModo.setText("Novo serviço");
        txtNome.clear();
        txtPreco.clear();
        lblStatus.setText("");
        txtNome.requestFocus();
    }

    @FXML
    private void salvar() {
        try {
            Servico selecionado = tabela.getSelectionModel().getSelectedItem();
            Servico salvo = service.salvar(selecionado == null ? null : selecionado.getId(),
                    txtNome.getText(), txtPreco.getText());
            recarregar();
            todos.stream().filter(s -> s.getId().equals(salvo.getId())).findFirst()
                    .ifPresent(s -> tabela.getSelectionModel().select(s));
            lblStatus.setText("Serviço salvo: " + salvo.getNome() + ".");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void excluir() {
        Servico s = tabela.getSelectionModel().getSelectedItem();
        if (s == null) {
            Alertas.aviso("Clique em um serviço da lista primeiro.");
            return;
        }
        if (!Alertas.confirmar("Excluir o serviço " + s.getNome() + "?")) return;
        try {
            service.excluir(s.getId());
            recarregar();
            novo();
            lblStatus.setText("Serviço excluído.");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }
}
