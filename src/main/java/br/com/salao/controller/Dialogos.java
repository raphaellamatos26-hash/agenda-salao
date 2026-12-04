package br.com.salao.controller;

import br.com.salao.model.Cliente;
import br.com.salao.service.ClienteService;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.Optional;

/** Janelas pequenas usadas por mais de uma tela. */
public final class Dialogos {
    private Dialogos() { }

    /**
     * Cadastro rápido de cliente (usado na tela de agendamentos quando o nome digitado ainda não existe).
     * Só fecha quando os dados estão corretos ou quando a pessoa cancela.
     */
    public static Optional<Cliente> cadastrarCliente(String nomeSugerido) {
        ClienteService service = new ClienteService();
        Dialog<Cliente> dialogo = new Dialog<>();
        dialogo.setTitle("Nova cliente");
        dialogo.setHeaderText("Esta cliente ainda não está cadastrada.\nInforme o telefone para cadastrar.");
        Alertas.estilizar(dialogo);

        TextField nome = new TextField(nomeSugerido);
        TextField telefone = new TextField();
        telefone.setPromptText("(62) 99999-9999");
        VBox campos = new VBox(8, new Label("Nome *"), nome, new Label("Telefone *"), telefone);
        campos.setPrefWidth(340);
        dialogo.getDialogPane().setContent(campos);

        ButtonType salvar = new ButtonType("Cadastrar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().addAll(salvar, cancelar);

        Cliente[] criada = new Cliente[1];
        Button botaoSalvar = (Button) dialogo.getDialogPane().lookupButton(salvar);
        botaoSalvar.addEventFilter(ActionEvent.ACTION, evento -> {
            try {
                criada[0] = service.salvar(null, nome.getText(), telefone.getText());
            } catch (Exception e) {
                Alertas.erro(e);
                evento.consume(); // mantém a janela aberta para corrigir
            }
        });
        dialogo.setResultConverter(botao -> botao == salvar ? criada[0] : null);
        Platform.runLater(telefone::requestFocus);
        return dialogo.showAndWait();
    }
}
