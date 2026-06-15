package com.escola.emprestimos;

import com.escola.emprestimos.model.Equipamento;
import com.escola.emprestimos.model.Professor;
import com.escola.emprestimos.model.Turma;
import com.escola.emprestimos.repository.EquipamentoRepository;
import com.escola.emprestimos.repository.ProfessorRepository;
import com.escola.emprestimos.repository.TurmaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SistemaEmprestimosApplication {

    public static void main(String[] args) {
        SpringApplication.run(SistemaEmprestimosApplication.class, args);
    }

    @Bean
    CommandLineRunner carregarDadosIniciais(ProfessorRepository professorRepository,
                                            TurmaRepository turmaRepository,
                                            EquipamentoRepository equipamentoRepository) {
        return args -> {
            if (professorRepository.count() == 0) {
                professorRepository.save(new Professor("João Silva"));
                professorRepository.save(new Professor("Maria Souza"));
                professorRepository.save(new Professor("Carlos Oliveira"));
                professorRepository.save(new Professor("Ana Paula"));
            }

            if (turmaRepository.count() == 0) {
                turmaRepository.save(new Turma("1º DS"));
                turmaRepository.save(new Turma("2º DS"));
                turmaRepository.save(new Turma("3º DS"));
                turmaRepository.save(new Turma("1º ADM"));
                turmaRepository.save(new Turma("2º ADM"));
            }

            if (equipamentoRepository.count() == 0) {
                for (int i = 1; i <= 20; i++) {
                    String numero = String.format("%02d", i);
                    equipamentoRepository.save(new Equipamento("CHR-" + numero, "Chromebook " + numero, "Chromebook"));
                }
                for (int i = 1; i <= 10; i++) {
                    String numero = String.format("%02d", i);
                    equipamentoRepository.save(new Equipamento("TAB-" + numero, "Tablet " + numero, "Tablet"));
                }
            }
        };
    }
}
