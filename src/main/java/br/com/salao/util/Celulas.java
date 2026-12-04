package br.com.salao.util;

import br.com.salao.model.StatusAgendamento;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

/** Células de tabela reaproveitadas em várias telas. */
public final class Celulas {
    private Celulas() { }

    /** Mostra a situação do agendamento como uma etiqueta colorida. */
    public static <T> void etiquetaStatus(TableColumn<T, StatusAgendamento> coluna) {
        coluna.setCellFactory(c -> new TableCell<T, StatusAgendamento>() {
            @Override protected void updateItem(StatusAgendamento status, boolean vazio) {
                super.updateItem(status, vazio);
                setText(null);
                if (vazio || status == null) {
                    setGraphic(null);
                    return;
                }
                Label etiqueta = new Label(status.getDescricao());
                etiqueta.getStyleClass().addAll("etiqueta", "etiqueta-" + status.name().toLowerCase());
                setGraphic(etiqueta);
            }
        });
    }
}
