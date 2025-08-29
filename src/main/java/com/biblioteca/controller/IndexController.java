package com.biblioteca.controller;

import com.biblioteca.service.LivroService;
import com.biblioteca.service.UsuarioService;
import com.biblioteca.service.EmprestimoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {

    @Autowired
    private LivroService livroService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private EmprestimoService emprestimoService;

    @GetMapping("/")
    public String index(Model model) {
        // Adiciona as estatísticas para a página inicial
        model.addAttribute("totalLivros", livroService.listarTodos().size());
        model.addAttribute("totalUsuarios", usuarioService.listarTodos().size());
        model.addAttribute("emprestimosAtivos", emprestimoService.listarEmprestimosAtivos().size());
        return "index";
    }
}
