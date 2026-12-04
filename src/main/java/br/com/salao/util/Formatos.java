package br.com.salao.util;

import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.function.Function;

/** Formatação e leitura de datas, horários, valores e textos nas telas. */
public final class Formatos {
    public static final Locale BRASIL = Locale.of("pt", "BR");
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter DATA_CURTA = DateTimeFormatter.ofPattern("dd/MM/yy");
    private static final DateTimeFormatter DIA_SEMANA = DateTimeFormatter.ofPattern("EEE dd/MM", BRASIL);
    private static final DateTimeFormatter DATA_EXTENSO = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", BRASIL);
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(BRASIL);

    private Formatos() { }

    public static String data(LocalDate data) { return data == null ? "" : DATA.format(data); }

    public static String dataHora(LocalDateTime dh) { return dh == null ? "" : DATA_HORA.format(dh); }

    /** Ex.: "qui 04/12" (para a lista de próximos horários). */
    public static String diaCurto(LocalDate data) { return data == null ? "" : DIA_SEMANA.format(data); }

    /** Ex.: "Quinta-feira, 4 de dezembro". */
    public static String dataPorExtenso(LocalDate data) {
        String texto = DATA_EXTENSO.format(data);
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    public static String moeda(BigDecimal valor) { return MOEDA.format(valor == null ? BigDecimal.ZERO : valor); }

    /** Texto sem acentos e em minúsculas, para buscas. */
    public static String normalizar(String texto) {
        if (texto == null) return "";
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }

    /** Só os dígitos (para buscar telefone com ou sem máscara). */
    public static String digitos(String texto) { return texto == null ? "" : texto.replaceAll("\\D", ""); }

    /** DatePicker que aceita escolha no calendário ou digitação no formato dd/mm/aaaa. */
    public static void configurarDatePicker(DatePicker... pickers) {
        for (DatePicker picker : pickers) {
            picker.setPromptText("dd/mm/aaaa");
            picker.setConverter(new StringConverter<LocalDate>() {
                @Override public String toString(LocalDate d) { return data(d); }
                @Override public LocalDate fromString(String texto) {
                    if (texto == null || texto.isBlank()) return null;
                    try { return LocalDate.parse(texto.trim(), DATA); }
                    catch (DateTimeParseException e) { return null; }
                }
            });
        }
    }

    /** Lê a data; se foi digitada à mão e ainda não confirmada, converte o texto do campo. */
    public static LocalDate lerData(DatePicker picker) {
        LocalDate valor = picker.getValue();
        if (valor == null) valor = picker.getConverter().fromString(picker.getEditor().getText());
        return valor;
    }

    /** Mostra uma coluna de data/hora com o formato escolhido, mantendo a ordenação correta. */
    public static <T> void formatarColuna(TableColumn<T, LocalDateTime> coluna, DateTimeFormatter formato) {
        formatarColuna(coluna, dh -> dh == null ? "" : formato.format(dh));
    }

    public static <T, V> void formatarColuna(TableColumn<T, V> coluna, Function<V, String> texto) {
        coluna.setCellFactory(c -> new TableCell<T, V>() {
            @Override protected void updateItem(V valor, boolean vazio) {
                super.updateItem(valor, vazio);
                setText(vazio || valor == null ? null : texto.apply(valor));
            }
        });
    }
}
