package com.escola.emprestimos.repository;

import com.escola.emprestimos.model.Emprestimo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
    List<Emprestimo> findByAtivoTrueOrderByDataEmprestimoDesc();
    List<Emprestimo> findAllByOrderByDataEmprestimoDesc();
}
