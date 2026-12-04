package br.com.salao.controller;

import br.com.salao.model.Agendamento;
import br.com.salao.model.Cliente;
import br.com.salao.model.StatusAgendamento;
import br.com.salao.service.AgendamentoService;
import br.com.salao.service.ClienteService;
import br.com.salao.service.FidelidadeService;
import br.com.salao.service.RelatorioService;
import br.com.salao.util.Celulas;
import br.com.salao.util.Formatos;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/** Tela inicial: agenda do dia, números principais e próximos horários. */
public class InicioController implements ControladorFilho {
    private final AgendamentoService agendamentos = new AgendamentoService();
    private final ClienteService clientes = new ClienteService();
    private final RelatorioService relatorios = new RelatorioService();
    private PrincipalController principal;

    @FXML private Label lblSaudacao, lblData;
    @FXML private Label lblHoje, lblHojeDetalhe, lblClientes, lblRecompensas, lblRecompensasDetalhe;
    @FXML private Label lblProximo, lblProximoDetalhe;
    @FXML private TableView<Agendamento> tabelaHoje;
    @FXML private TableColumn<Agendamento, LocalDateTime> colHora;
    @FXML private TableColumn<Agendamento, String> colCliente, colProfissional, colServicos;
    @FXML private TableColumn<Agendamento, StatusAgendamento> colStatus;
    @FXML private ListView<Agendamento> listaProximos;

    @Override
    public void setPrincipal(PrincipalController principal) { this.principal = principal; }

    @FXML
    private void initialize() {
        int hora = LocalTime.now().getHour();
        lblSaudacao.setText(hora < 12 ? "Bom dia!" : hora < 18 ? "Boa tarde!" : "Boa noite!");
        lblData.setText(Formatos.dataPorExtenso(LocalDate.now()));

        colHora.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getDataHora()));
        Formatos.formatarColuna(colHora, Formatos.HORA);
        colCliente.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCliente().getNome()));
        colProfissional.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNomeProfissional()));
        colServicos.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getDescricaoServicos()));
        colStatus.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getStatus()));
        Celulas.etiquetaStatus(colStatus);
        tabelaHoje.setPlaceholder(new Label("Nenhum agendamento para hoje."));

        listaProximos.setPlaceholder(new Label("Nenhum horário marcado."));
        listaProximos.setCellFactory(l -> new ListCell<>() {
            @Override protected void updateItem(Agendamento a, boolean vazio) {
                super.updateItem(a, vazio);
                if (vazio || a == null) { setGraphic(null); setText(null); return; }
                Label hora = new Label(Formatos.HORA.format(a.getDataHora()));
                hora.getStyleClass().add("proximo-hora");
                Label dia = new Label(Formatos.diaCurto(a.getDataHora().toLocalDate()));
                dia.getStyleClass().add("proximo-dia");
                VBox quando = new VBox(0, hora, dia);
                quando.setAlignment(Pos.CENTER);
                quando.setMinWidth(70);
                Label nome = new Label(a.getCliente().getNome());
                nome.getStyleClass().add("proximo-nome");
                Label servicos = new Label(a.getDescricaoServicos()
                        + (a.getProfissional() == null ? "" : "  ·  com " + a.getNomeProfissional()));
                servicos.getStyleClass().add("proximo-servicos");
                servicos.setWrapText(true);
                HBox linha = new HBox(12, quando, new VBox(2, nome, servicos));
                linha.setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(linha);
            }
        });
        listaProximos.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) principal.abrirAgendamentos();
        });
        carregar();
    }

    private void carregar() {
        try {
            LocalDate hoje = LocalDate.now();
            tabelaHoje.getItems().setAll(agendamentos.doDia(hoje));

            Map<StatusAgendamento, Long> resumo = relatorios.resumoDoDia(hoje);
            long total = resumo.values().stream().mapToLong(Long::longValue).sum();
            lblHoje.setText(String.valueOf(total));
            lblHojeDetalhe.setText(resumo.get(StatusAgendamento.AGENDADO) + " a fazer, "
                    + resumo.get(StatusAgendamento.CONCLUIDO) + " feito(s), "
                    + resumo.get(StatusAgendamento.CANCELADO) + " cancelado(s)");

            List<Cliente> todas = clientes.listar();
            lblClientes.setText(String.valueOf(todas.size()));
            List<Cliente> comRecompensa = todas.stream().filter(Cliente::temRecompensaDisponivel).toList();
            lblRecompensas.setText(String.valueOf(comRecompensa.size()));
            lblRecompensasDetalhe.setText(comRecompensa.isEmpty() ? "nenhuma cliente com 10 pontos"
                    : comRecompensa.size() == 1 ? comRecompensa.get(0).getNome()
                    : "clientes com 10 pontos ou mais");

            List<Agendamento> proximos = agendamentos.proximos(15);
            listaProximos.getItems().setAll(proximos);
            if (proximos.isEmpty()) {
                lblProximo.setText("--:--");
                lblProximoDetalhe.setText("nenhum horário marcado");
            } else {
                Agendamento p = proximos.get(0);
                lblProximo.setText(Formatos.HORA.format(p.getDataHora()));
                boolean ehHoje = p.getDataHora().toLocalDate().equals(hoje);
                lblProximoDetalhe.setText((ehHoje ? "hoje" : Formatos.diaCurto(p.getDataHora().toLocalDate()))
                        + " · " + p.getCliente().getNome());
            }
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void concluir() {
        Agendamento a = selecionado();
        if (a == null) return;
        try {
            agendamentos.concluir(a.getId());
            AgendamentosController.oferecerPonto(new FidelidadeService(), a);
            carregar();
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void cancelar() {
        Agendamento a = selecionado();
        if (a == null) return;
        if (!Alertas.confirmar("Cancelar o horário de " + a.getCliente().getNome() + " às "
                + Formatos.HORA.format(a.getDataHora()) + "?")) return;
        try {
            agendamentos.cancelar(a.getId());
            carregar();
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    private Agendamento selecionado() {
        Agendamento a = tabelaHoje.getSelectionModel().getSelectedItem();
        if (a == null) Alertas.aviso("Clique em um agendamento da agenda de hoje.");
        return a;
    }

    @FXML private void novoAgendamento() { principal.abrirAgendamentos(); }
    @FXML private void novaCliente() { principal.abrirClientes(); }
    @FXML private void abrirAgendamentos() { principal.abrirAgendamentos(); }
}
