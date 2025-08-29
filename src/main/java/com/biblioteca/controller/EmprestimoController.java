package com.biblioteca.controller;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Usuario;
import com.biblioteca.service.EmprestimoService;
import com.biblioteca.service.LivroService;
import com.biblioteca.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {
    @Autowired
    private EmprestimoService emprestimoService;

    @Autowired
    private LivroService livroService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String listarEmprestimos(Model model) {
        model.addAttribute("emprestimos", emprestimoService.listarTodos());
        return "emprestimo/listar";
    }

    @GetMapping("/ativos")
    public String listarEmprestimosAtivos(Model model) {
        model.addAttribute("emprestimos", emprestimoService.listarEmprestimosAtivos());
        return "emprestimo/listar";
    }

    @GetMapping("/realizar")
    public String mostrarFormularioRealizarEmprestimo(Model model) {
        List<Livro> livrosDisponiveis = livroService.listarDisponiveis();
        List<Usuario> usuarios = usuarioService.listarTodos();

        model.addAttribute("livros", livrosDisponiveis);
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("emprestimo", new Emprestimo());

        return "emprestimo/realizar";
    }

    @PostMapping("/realizar")
    public String realizarEmprestimo(@RequestParam Long livroId, @RequestParam Long usuarioId) {
        Emprestimo emprestimo = emprestimoService.realizarEmprestimo(livroId, usuarioId);
        if (emprestimo != null) {
            return "redirect:/emprestimos/ativos";
        }
        return "redirect:/emprestimos/realizar?erro";
    }

    @GetMapping("/devolver/{id}")
    public String devolverLivro(@PathVariable Long id, Model model) {
        Optional<Emprestimo> emprestimo = emprestimoService.buscarPorId(id);
        if (emprestimo.isPresent()) {
            model.addAttribute("emprestimo", emprestimo.get());
            return "emprestimo/devolver";
        }
        return "redirect:/emprestimos/ativos";
    }

    @PostMapping("/devolver/{id}")
    public String processarDevolucao(@PathVariable Long id) {
        Emprestimo emprestimo = emprestimoService.devolverLivro(id);
        if (emprestimo != null) {
            return "redirect:/emprestimos";
        }
        return "redirect:/emprestimos/ativos";
    }
}