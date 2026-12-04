package br.com.salao.service;

import br.com.salao.dao.JpaUtil;
import br.com.salao.dao.ProfissionalDao;
import br.com.salao.exception.RegraNegocioException;
import br.com.salao.model.Profissional;

import java.util.List;

public class ProfissionalService {

    public List<Profissional> listar() {
        return JpaUtil.consultar(em -> new ProfissionalDao(em).listar());
    }

    /** id nulo cadastra uma profissional nova; com id, altera a existente. */
    public Profissional salvar(Long id, String nome, String especialidade) {
        String nomeValido = Validacao.nome(nome, "nome");
        String esp = especialidade == null ? "" : especialidade.trim().replaceAll("\\s+", " ");
        if (esp.length() > 60) throw new RegraNegocioException("A especialidade deve ter no máximo 60 caracteres.");
        String espValida = esp.isEmpty() ? null : esp;
        return JpaUtil.transacao(em -> {
            ProfissionalDao dao = new ProfissionalDao(em);
            if (dao.existeNome(nomeValido, id))
                throw new RegraNegocioException("Já existe uma profissional com esse nome.");
            if (id == null) return dao.salvar(new Profissional(nomeValido, espValida));
            Profissional p = dao.buscarPorId(id)
                    .orElseThrow(() -> new RegraNegocioException("Profissional não encontrada."));
            p.setNome(nomeValido);
            p.setEspecialidade(espValida);
            return p;
        });
    }

    public void excluir(Long id) {
        JpaUtil.executarTransacao(em -> {
            ProfissionalDao dao = new ProfissionalDao(em);
            Profissional p = dao.buscarPorId(id)
                    .orElseThrow(() -> new RegraNegocioException("Profissional não encontrada."));
            long usos = dao.contarAgendamentos(id);
            if (usos > 0)
                throw new RegraNegocioException(p.getNome() + " já tem " + usos
                        + " agendamento(s) e não pode ser excluída. Se ela saiu do salão, troque a profissional desses horários antes.");
            dao.remover(p);
        });
    }
}
