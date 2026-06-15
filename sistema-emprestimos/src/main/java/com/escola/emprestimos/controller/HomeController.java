package com.escola.emprestimos.controller;

import com.escola.emprestimos.repository.EmprestimoRepository;
import com.escola.emprestimos.repository.EquipamentoRepository;
import com.escola.emprestimos.repository.OcorrenciaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final EmprestimoRepository emprestimoRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final OcorrenciaRepository ocorrenciaRepository;

    public HomeController(EmprestimoRepository emprestimoRepository,
                          EquipamentoRepository equipamentoRepository,
                          OcorrenciaRepository ocorrenciaRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.equipamentoRepository = equipamentoRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("emprestimosAtivos", emprestimoRepository.findByAtivoTrueOrderByDataEmprestimoDesc().size());
        model.addAttribute("totalEquipamentos", equipamentoRepository.count());
        model.addAttribute("ocorrencias", ocorrenciaRepository.count());
        return "dashboard";
    }
}
