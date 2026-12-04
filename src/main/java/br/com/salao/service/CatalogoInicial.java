package br.com.salao.service;

import br.com.salao.dao.JpaUtil;
import br.com.salao.dao.ProfissionalDao;
import br.com.salao.dao.ServicoDao;
import br.com.salao.model.Profissional;
import br.com.salao.model.Servico;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Cadastra uma lista inicial de serviços na primeira execução (não são dados pessoais).
 * Os nomes e preços podem ser alterados na tela Serviços.
 */
public final class CatalogoInicial {
    private CatalogoInicial() { }

    public static void semearSeVazio() {
        JpaUtil.executarTransacao(em -> {
            ServicoDao dao = new ServicoDao(em);
            if (dao.contar() > 0) return;
            dao.salvar(new Servico("Corte", preco("50")));
            dao.salvar(new Servico("Escova", preco("40")));
            dao.salvar(new Servico("Manicure", preco("30")));
            dao.salvar(new Servico("Pedicure", preco("35")));
            dao.salvar(new Servico("Hidratação", preco("60")));
            dao.salvar(new Servico("Coloração", preco("120")));
            dao.salvar(new Servico("Design de sobrancelha", preco("30")));
        });
    }

    /**
     * Na primeira vez, cadastra as profissionais do salão a partir do arquivo profissionais.txt
     * que fica na pasta do programa (uma por linha: Nome;Especialidade). O arquivo vai só no
     * pacote instalado no salão, não no repositório, porque tem nomes de pessoas reais.
     */
    public static void semearProfissionais() {
        Path arquivo = pastaDoPrograma().resolve("profissionais.txt");
        if (!Files.isRegularFile(arquivo)) return;
        List<String> linhas;
        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Não foi possível ler " + arquivo + ": " + e.getMessage());
            return;
        }
        JpaUtil.executarTransacao(em -> {
            ProfissionalDao dao = new ProfissionalDao(em);
            if (dao.contar() > 0) return;
            for (String linha : linhas) {
                String[] partes = linha.replace("\uFEFF", "").split(";", 2);
                String nome = partes[0].trim();
                if (nome.isEmpty() || nome.startsWith("#")) continue;
                String especialidade = partes.length > 1 && !partes[1].isBlank() ? partes[1].trim() : null;
                if (!dao.existeNome(nome, null)) dao.salvar(new Profissional(nome, especialidade));
            }
        });
    }

    /** Pasta onde está o .jar do sistema (no programa instalado, a pasta app). */
    private static Path pastaDoPrograma() {
        try {
            Path local = Path.of(CatalogoInicial.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return Files.isDirectory(local) ? local : local.getParent();
        } catch (Exception e) {
            return Path.of(".");
        }
    }

    private static BigDecimal preco(String valor) { return new BigDecimal(valor).setScale(2); }
}
