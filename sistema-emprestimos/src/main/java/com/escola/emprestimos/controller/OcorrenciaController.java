package com.escola.emprestimos.controller;

import com.escola.emprestimos.repository.OcorrenciaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ocorrencias")
public class OcorrenciaController {

    private final OcorrenciaRepository ocorrenciaRepository;

    public OcorrenciaController(OcorrenciaRepository ocorrenciaRepository) {
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("ocorrencias", ocorrenciaRepository.findAllByOrderByDataRegistroDesc());
        return "ocorrencias";
    }
}
