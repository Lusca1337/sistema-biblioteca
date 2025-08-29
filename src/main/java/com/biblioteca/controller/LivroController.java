package com.biblioteca.controller;

import com.biblioteca.model.Livro;
import com.biblioteca.service.LivroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/livros")
public class LivroController {
    @Autowired
    private LivroService livroService;

    @GetMapping
    public String listarLivros(Model model) {
        List<Livro> livros = livroService.listarTodos();
        model.addAttribute("livros", livros);
        return "livro/listar";
    }

    @GetMapping("/novo")
    public String mostrarFormularioNovoLivro(Model model) {
        model.addAttribute("livro", new Livro());
        return "livro/cadastrar";
    }

    @PostMapping
    public String salvarLivro(@ModelAttribute Livro livro) {
        livroService.salvar(livro);
        return "redirect:/livros";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditarLivro(@PathVariable Long id, Model model) {
        Optional<Livro> livro = livroService.buscarPorId(id);
        if (livro.isPresent()) {
            model.addAttribute("livro", livro.get());
            return "livro/editar";
        }
        return "redirect:/livros";
    }

    @PostMapping("/editar/{id}")
    public String atualizarLivro(@PathVariable Long id, @ModelAttribute Livro livro) {
        livro.setId(id);
        livroService.salvar(livro);
        return "redirect:/livros";
    }

    @GetMapping("/excluir/{id}")
    public String excluirLivro(@PathVariable Long id) {
        livroService.excluir(id);
        return "redirect:/livros";
    }

    @GetMapping("/buscar")
    public String buscarLivros(@RequestParam String titulo, Model model) {
        List<Livro> livros = livroService.buscarPorTitulo(titulo);
        model.addAttribute("livros", livros);
        return "livro/listar";
    }
}