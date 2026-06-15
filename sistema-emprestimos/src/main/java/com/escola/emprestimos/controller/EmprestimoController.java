package com.escola.emprestimos.controller;

import com.escola.emprestimos.model.*;
import com.escola.emprestimos.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final ProfessorRepository professorRepository;
    private final TurmaRepository turmaRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final ItemEmprestimoRepository itemEmprestimoRepository;
    private final OcorrenciaRepository ocorrenciaRepository;

    public EmprestimoController(ProfessorRepository professorRepository,
                                TurmaRepository turmaRepository,
                                EquipamentoRepository equipamentoRepository,
                                EmprestimoRepository emprestimoRepository,
                                ItemEmprestimoRepository itemEmprestimoRepository,
                                OcorrenciaRepository ocorrenciaRepository) {
        this.professorRepository = professorRepository;
        this.turmaRepository = turmaRepository;
        this.equipamentoRepository = equipamentoRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.itemEmprestimoRepository = itemEmprestimoRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    @GetMapping("/novo")
    public String novoEmprestimo(Model model) {
        model.addAttribute("professores", professorRepository.findAll());
        model.addAttribute("turmas", turmaRepository.findAll());
        model.addAttribute("equipamentos", equipamentoRepository.findByDisponivelTrueAndEmManutencaoFalseOrderByNomeAsc());
        return "novo-emprestimo";
    }

    @PostMapping("/salvar")
    public String salvarEmprestimo(@RequestParam Long professorId,
                                   @RequestParam Long turmaId,
                                   @RequestParam(name = "equipamentosIds", required = false) List<Long> equipamentosIds,
                                   RedirectAttributes redirectAttributes) {
        if (equipamentosIds == null || equipamentosIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Selecione pelo menos um equipamento.");
            return "redirect:/emprestimos/novo";
        }

        Professor professor = professorRepository.findById(professorId).orElseThrow();
        Turma turma = turmaRepository.findById(turmaId).orElseThrow();

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setProfessor(professor);
        emprestimo.setTurma(turma);
        emprestimo.setDataEmprestimo(LocalDateTime.now());
        emprestimo.setAtivo(true);
        emprestimoRepository.save(emprestimo);

        for (Long equipamentoId : equipamentosIds) {
            Equipamento equipamento = equipamentoRepository.findById(equipamentoId).orElseThrow();
            equipamento.setDisponivel(false);
            equipamentoRepository.save(equipamento);

            ItemEmprestimo item = new ItemEmprestimo(emprestimo, equipamento);
            itemEmprestimoRepository.save(item);
        }

        redirectAttributes.addFlashAttribute("sucesso", "Empréstimo registrado com sucesso.");
        return "redirect:/emprestimos/ativos";
    }

    @GetMapping("/ativos")
    public String emprestimosAtivos(Model model) {
        model.addAttribute("emprestimos", emprestimoRepository.findByAtivoTrueOrderByDataEmprestimoDesc());
        return "emprestimos";
    }

    @GetMapping("/historico")
    public String historico(Model model) {
        model.addAttribute("emprestimos", emprestimoRepository.findAllByOrderByDataEmprestimoDesc());
        return "historico";
    }

    @GetMapping("/{id}/devolver")
    public String telaDevolucao(@PathVariable Long id, Model model) {
        Emprestimo emprestimo = emprestimoRepository.findById(id).orElseThrow();
        model.addAttribute("emprestimo", emprestimo);
        return "devolucao";
    }

    @PostMapping("/{id}/devolver")
    public String devolver(@PathVariable Long id,
                           @RequestParam(name = "equipamentoId", required = false) List<Long> equipamentoIds,
                           @RequestParam(name = "tipo", required = false) List<String> tipos,
                           @RequestParam(name = "descricao", required = false) List<String> descricoes,
                           RedirectAttributes redirectAttributes) {
        Emprestimo emprestimo = emprestimoRepository.findById(id).orElseThrow();

        for (ItemEmprestimo item : emprestimo.getItens()) {
            Equipamento equipamento = item.getEquipamento();
            equipamento.setDisponivel(true);
            equipamentoRepository.save(equipamento);
        }

        if (equipamentoIds != null) {
            for (int i = 0; i < equipamentoIds.size(); i++) {
                String descricao = descricoes != null && descricoes.size() > i ? descricoes.get(i) : "";
                String tipo = tipos != null && tipos.size() > i ? tipos.get(i) : "";

                if (descricao != null && !descricao.trim().isEmpty()) {
                    Equipamento equipamento = equipamentoRepository.findById(equipamentoIds.get(i)).orElseThrow();
                    Ocorrencia ocorrencia = new Ocorrencia();
                    ocorrencia.setEmprestimo(emprestimo);
                    ocorrencia.setEquipamento(equipamento);
                    ocorrencia.setTipo(tipo);
                    ocorrencia.setDescricao(descricao.trim());
                    ocorrencia.setDataRegistro(LocalDateTime.now());
                    ocorrenciaRepository.save(ocorrencia);
                }
            }
        }

        emprestimo.setAtivo(false);
        emprestimo.setDataDevolucao(LocalDateTime.now());
        emprestimoRepository.save(emprestimo);

        redirectAttributes.addFlashAttribute("sucesso", "Devolução registrada com sucesso.");
        return "redirect:/emprestimos/ativos";
    }
}
