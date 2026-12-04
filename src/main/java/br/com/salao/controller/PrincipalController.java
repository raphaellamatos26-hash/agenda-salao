package br.com.salao.controller;

import br.com.salao.model.Cliente;
import br.com.salao.service.BackupService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

/**
 * Janela principal: menu e navegação entre as telas (cada tela é um FXML).
 * Na janela larga o menu fica na lateral; na estreita vira um botão "Menu" no topo.
 */
public class PrincipalController {
    private static final double LARGURA_COMPACTA = 760;

    @FXML private BorderPane raiz;
    @FXML private HBox barraCompacta;
    @FXML private MenuButton menuCompacto;
    @FXML private VBox menuLateral;
    @FXML private ScrollPane rolagem;
    @FXML private StackPane conteudo;
    @FXML private ToggleButton btnInicio, btnAgendamentos, btnClientes, btnFidelidade, btnHistorico, btnProfissionais, btnServicos;

    private final ToggleGroup grupoMenu = new ToggleGroup();

    @FXML
    private void initialize() {
        for (ToggleButton b : new ToggleButton[]{btnInicio, btnAgendamentos, btnClientes, btnFidelidade, btnHistorico, btnProfissionais, btnServicos}) {
            b.setToggleGroup(grupoMenu);
            MenuItem item = new MenuItem(b.getText());
            item.setOnAction(e -> b.fire());
            menuCompacto.getItems().add(item);
        }
        MenuItem backup = new MenuItem("Fazer backup agora");
        backup.setOnAction(e -> fazerBackup());
        menuCompacto.getItems().add(backup);

        raiz.widthProperty().addListener((obs, antigo, largura) -> ajustarMenu(largura.doubleValue()));
        abrirInicio();
    }

    private void ajustarMenu(double largura) {
        boolean compacto = largura < LARGURA_COMPACTA;
        barraCompacta.setVisible(compacto);
        barraCompacta.setManaged(compacto);
        menuLateral.setVisible(!compacto);
        menuLateral.setManaged(!compacto);
        raiz.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("compacto"), compacto);
    }

    @FXML public void abrirInicio() { abrir("inicio", btnInicio); }
    @FXML public void abrirAgendamentos() { abrir("agendamentos", btnAgendamentos); }
    @FXML public void abrirClientes() { abrir("clientes", btnClientes); }
    @FXML public void abrirFidelidade() { abrir("fidelidade", btnFidelidade); }
    @FXML public void abrirHistorico() { abrir("historico", btnHistorico); }
    @FXML public void abrirProfissionais() { abrir("profissionais", btnProfissionais); }
    @FXML public void abrirServicos() { abrir("servicos", btnServicos); }

    /** Abre a tela de agendamentos com a cliente já escolhida no formulário. */
    public void agendarPara(Cliente cliente) {
        AgendamentosController tela = abrir("agendamentos", btnAgendamentos);
        tela.novoPara(cliente);
    }

    public void abrirHistoricoDe(Cliente cliente) {
        HistoricoController tela = abrir("historico", btnHistorico);
        tela.mostrar(cliente);
    }

    public void abrirFidelidadeDe(Cliente cliente) {
        FidelidadeController tela = abrir("fidelidade", btnFidelidade);
        tela.selecionar(cliente.getId());
    }

    @FXML
    private void fazerBackup() {
        try {
            Path arquivo = BackupService.fazerBackup();
            Alertas.info("Backup concluído", "Cópia de segurança criada em:\n" + arquivo);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    private <T> T abrir(String tela, ToggleButton botao) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/" + tela + ".fxml"));
            Parent raizTela = loader.load();
            T controlador = loader.getController();
            if (controlador instanceof ControladorFilho filho) filho.setPrincipal(this);
            conteudo.getChildren().setAll(raizTela);
            rolagem.setVvalue(0);
            botao.setSelected(true);
            return controlador;
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível abrir a tela " + tela, e);
        }
    }
}
