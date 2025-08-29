package com.biblioteca.service;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Usuario;
import com.biblioteca.repository.EmprestimoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class EmprestimoService {
    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Autowired
    private LivroService livroService;

    @Autowired
    private UsuarioService usuarioService;

    private static final double VALOR_MULTA_POR_DIA = 2.0;

    public List<Emprestimo> listarTodos() {
        return emprestimoRepository.findAll();
    }

    public List<Emprestimo> listarEmprestimosAtivos() {
        return emprestimoRepository.findByDevolvidoFalse();
    }

    public Optional<Emprestimo> buscarPorId(Long id) {
        return emprestimoRepository.findById(id);
    }

    public Emprestimo realizarEmprestimo(Long livroId, Long usuarioId) {
        Optional<Livro> livroOpt = livroService.buscarPorId(livroId);
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorId(usuarioId);

        if (livroOpt.isPresent() && usuarioOpt.isPresent() && livroOpt.get().isDisponivel()) {
            Livro livro = livroOpt.get();
            Usuario usuario = usuarioOpt.get();

            Emprestimo emprestimo = new Emprestimo();
            emprestimo.setLivro(livro);
            emprestimo.setUsuario(usuario);
            emprestimo.setDataEmprestimo(LocalDate.now());
            emprestimo.setDataDevolucaoPrevista(LocalDate.now().plusDays(14));
            emprestimo.setDevolvido(false);

            livro.setDisponivel(false);
            livroService.salvar(livro);

            return emprestimoRepository.save(emprestimo);
        }
        return null;
    }

    public Emprestimo devolverLivro(Long emprestimoId) {
        Optional<Emprestimo> emprestimoOpt = emprestimoRepository.findById(emprestimoId);

        if (emprestimoOpt.isPresent()) {
            Emprestimo emprestimo = emprestimoOpt.get();
            emprestimo.setDevolvido(true);
            emprestimo.setDataDevolucaoReal(LocalDate.now());

            // Calcular multa se houver atraso
            if (emprestimo.getDataDevolucaoReal().isAfter(emprestimo.getDataDevolucaoPrevista())) {
                long diasAtraso = ChronoUnit.DAYS.between(
                        emprestimo.getDataDevolucaoPrevista(),
                        emprestimo.getDataDevolucaoReal());
                double multa = diasAtraso * VALOR_MULTA_POR_DIA;
                emprestimo.setMulta(multa);
            }

            // Liberar o livro
            Livro livro = emprestimo.getLivro();
            livro.setDisponivel(true);
            livroService.salvar(livro);

            return emprestimoRepository.save(emprestimo);
        }
        return null;
    }

    public List<Emprestimo> listarEmprestimosPorUsuario(Long usuarioId) {
        return emprestimoRepository.findByUsuarioIdAndDevolvidoFalse(usuarioId);
    }
}