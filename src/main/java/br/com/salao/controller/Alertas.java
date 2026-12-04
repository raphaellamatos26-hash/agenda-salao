package br.com.salao.controller;

import br.com.salao.Main;
import br.com.salao.exception.AplicacaoException;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;

/** Caixas de diálogo padronizadas; erros mostram mensagens claras para quem usa o sistema. */
public final class Alertas {
    private Alertas() { }

    public static void erro(Throwable e) {
        String mensagem;
        if (e instanceof AplicacaoException) {
            mensagem = e.getMessage();
            if (e.getCause() != null) e.printStackTrace();
        } else {
            e.printStackTrace();
            mensagem = "Ocorreu um erro inesperado. Detalhe: " + e.getMessage();
        }
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensagem, ButtonType.OK);
        alerta.setTitle("Atenção");
        alerta.setHeaderText(null);
        estilizar(alerta);
        alerta.showAndWait();
    }

    public static void aviso(String mensagem) {
        erro(new AplicacaoException(mensagem));
    }

    public static void info(String titulo, String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensagem, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        estilizar(alerta);
        alerta.showAndWait();
    }

    public static boolean confirmar(String mensagem) {
        ButtonType sim = new ButtonType("Sim", ButtonType.YES.getButtonData());
        ButtonType nao = new ButtonType("Não", ButtonType.NO.getButtonData());
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensagem, sim, nao);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(null);
        estilizar(alerta);
        return alerta.showAndWait().orElse(nao) == sim;
    }

    /** Aplica o mesmo visual do sistema nas janelas de diálogo. */
    public static void estilizar(Dialog<?> dialogo) {
        var css = Alertas.class.getResource(Main.CSS);
        if (css != null) dialogo.getDialogPane().getStylesheets().add(css.toExternalForm());
    }
}
