package br.com.salao.util;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.ListChangeListener;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;

/**
 * Painel de duas partes que se adapta ao tamanho da janela:
 * na tela larga fica lado a lado (a primeira parte cresce e a segunda tem largura fixa);
 * na tela estreita (celular, janela pequena) fica uma embaixo da outra.
 */
public class PainelResponsivo extends GridPane {
    private final DoubleProperty limite = new SimpleDoubleProperty(860);
    private final DoubleProperty larguraLateral = new SimpleDoubleProperty(360);
    private Boolean empilhado;

    public PainelResponsivo() {
        setHgap(16);
        setVgap(16);
        widthProperty().addListener((obs, antigo, novo) -> reorganizar(false));
        getChildren().addListener((ListChangeListener<Node>) c -> reorganizar(true));
    }

    public double getLimite() { return limite.get(); }
    public void setLimite(double valor) { limite.set(valor); }
    public DoubleProperty limiteProperty() { return limite; }

    public double getLarguraLateral() { return larguraLateral.get(); }
    public void setLarguraLateral(double valor) { larguraLateral.set(valor); }
    public DoubleProperty larguraLateralProperty() { return larguraLateral; }

    public boolean isEmpilhado() { return Boolean.TRUE.equals(empilhado); }

    private void reorganizar(boolean forcar) {
        double largura = getWidth();
        if (largura <= 0 && !forcar) return;
        boolean deveEmpilhar = largura > 0 && largura < getLimite();
        if (!forcar && empilhado != null && empilhado == deveEmpilhar) return;
        empilhado = deveEmpilhar;

        getColumnConstraints().clear();
        getRowConstraints().clear();
        var filhos = getChildren();
        if (deveEmpilhar) {
            ColumnConstraints unica = new ColumnConstraints();
            unica.setHgrow(Priority.ALWAYS);
            unica.setFillWidth(true);
            getColumnConstraints().add(unica);
            for (int i = 0; i < filhos.size(); i++) {
                GridPane.setConstraints(filhos.get(i), 0, i);
                RowConstraints linha = new RowConstraints();
                linha.setVgrow(i == 0 ? Priority.ALWAYS : Priority.NEVER);
                linha.setValignment(VPos.TOP);
                getRowConstraints().add(linha);
            }
        } else {
            for (int i = 0; i < filhos.size(); i++) {
                GridPane.setConstraints(filhos.get(i), i, 0);
                ColumnConstraints coluna = new ColumnConstraints();
                if (i == 0) {
                    coluna.setHgrow(Priority.ALWAYS);
                    coluna.setMinWidth(280);
                } else {
                    coluna.setMinWidth(getLarguraLateral());
                    coluna.setPrefWidth(getLarguraLateral());
                    coluna.setMaxWidth(getLarguraLateral());
                }
                coluna.setFillWidth(true);
                getColumnConstraints().add(coluna);
            }
            RowConstraints linha = new RowConstraints();
            linha.setVgrow(Priority.ALWAYS);
            linha.setFillHeight(true);
            linha.setValignment(VPos.TOP);
            getRowConstraints().add(linha);
        }
    }
}
