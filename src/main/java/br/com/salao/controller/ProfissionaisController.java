package br.com.salao.controller;

import br.com.salao.model.Profissional;
import br.com.salao.service.ProfissionalService;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/** Tela das profissionais que atendem no salão: incluir, alterar e excluir. */
public class ProfissionaisController implements ControladorFilho {
    private final ProfissionalService service = new ProfissionalService();
    private final ObservableList<Profissional> todas = FXCollections.observableArrayList();

    @FXML private TextField txtNome, txtEspecialidade;
    @FXML private TableView<Profissional> tabela;
    @FXML private TableColumn<Profissional, String> colNome, colEspecialidade;
    @FXML private Label lblModo, lblStatus;

    @Override
    public void setPrincipal(PrincipalController principal) { }

    @FXML
    private void initialize() {
        colNome.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNome()));
        colEspecialidade.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().getEspecialidade() == null ? "" : d.getValue().getEspecialidade()));
        SortedList<Profissional> ordenadas = new SortedList<>(todas);
        ordenadas.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenadas);
        tabela.setPlaceholder(new Label("Nenhuma profissional cadastrada."));
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, p) -> {
            if (p == null) return;
            lblModo.setText("Editando: " + p.getNome());
            txtNome.setText(p.getNome());
            txtEspecialidade.setText(p.getEspecialidade() == null ? "" : p.getEspecialidade());
        });
        recarregar();
    }

    private void recarregar() {
        try {
            todas.setAll(service.listar());
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void novo() {
        tabela.getSelectionModel().clearSelection();
        lblModo.setText("Nova profissional");
        txtNome.clear();
        txtEspecialidade.clear();
        lblStatus.setText("");
        txtNome.requestFocus();
    }

    @FXML
    private void salvar() {
        try {
            Profissional selecionada = tabela.getSelectionModel().getSelectedItem();
            Profissional salva = service.salvar(selecionada == null ? null : selecionada.getId(),
                    txtNome.getText(), txtEspecialidade.getText());
            recarregar();
            todas.stream().filter(p -> p.getId().equals(salva.getId())).findFirst()
                    .ifPresent(p -> tabela.getSelectionModel().select(p));
            lblStatus.setText("Profissional salva: " + salva.getNome() + ".");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void excluir() {
        Profissional p = tabela.getSelectionModel().getSelectedItem();
        if (p == null) {
            Alertas.aviso("Clique em uma profissional da lista primeiro.");
            return;
        }
        if (!Alertas.confirmar("Excluir " + p.getNome() + " da lista de profissionais?")) return;
        try {
            service.excluir(p.getId());
            recarregar();
            novo();
            lblStatus.setText("Profissional excluída.");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }
}
