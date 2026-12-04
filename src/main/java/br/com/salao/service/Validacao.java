package br.com.salao.service;

import br.com.salao.exception.RegraNegocioException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Validações usadas pelos serviços, sempre com mensagem clara para quem usa o sistema. */
public final class Validacao {
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("H:mm");

    private Validacao() { }

    public static String nome(String valor, String campo) {
        String n = valor == null ? "" : valor.trim().replaceAll("\\s+", " ");
        if (n.length() < 2) throw new RegraNegocioException("Preencha o campo " + campo + ".");
        if (n.length() > 80) throw new RegraNegocioException("O campo " + campo + " deve ter no máximo 80 caracteres.");
        return n;
    }

    /** Aceita com ou sem máscara e devolve no formato (62) 99999-9999 ou (62) 3333-4444. */
    public static String telefone(String valor) {
        String digitos = valor == null ? "" : valor.replaceAll("\\D", "");
        if (digitos.startsWith("55") && digitos.length() > 11) digitos = digitos.substring(2);
        if (digitos.length() != 10 && digitos.length() != 11)
            throw new RegraNegocioException("Telefone inválido. Digite o DDD e o número, por exemplo: (62) 99999-9999");
        String ddd = digitos.substring(0, 2);
        String numero = digitos.substring(2);
        int corte = numero.length() - 4;
        return "(" + ddd + ") " + numero.substring(0, corte) + "-" + numero.substring(corte);
    }

    public static BigDecimal preco(String texto) {
        String t = texto == null ? "" : texto.trim().replace("R$", "").trim();
        // "1.250,50" -> 1250.50 | "35,5" -> 35.5 | "35.50" -> 35.50
        if (t.contains(",")) t = t.replace(".", "").replace(",", ".");
        try {
            BigDecimal valor = new BigDecimal(t).setScale(2, RoundingMode.HALF_UP);
            if (valor.signum() < 0 || valor.compareTo(new BigDecimal("100000")) >= 0) throw new NumberFormatException();
            return valor;
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("Preço inválido. Exemplo: 35,00");
        }
    }

    /** Lê o horário digitado, como 9:00, 09:30 ou 14h. */
    public static LocalTime hora(String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase().replace("h", ":").replace(".", ":");
        if (t.endsWith(":")) t = t + "00";
        if (t.matches("\\d{1,2}")) t = t + ":00";
        try {
            return LocalTime.parse(t, HORA);
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Horário inválido. Use o formato 14:30.");
        }
    }

    public static String observacao(String texto) {
        String t = texto == null ? "" : texto.trim();
        if (t.length() > 200) throw new RegraNegocioException("A observação deve ter no máximo 200 caracteres.");
        return t.isEmpty() ? null : t;
    }
}
