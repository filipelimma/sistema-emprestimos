package com.escola.emprestimos.repository;

import com.escola.emprestimos.model.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {
    List<Equipamento> findByDisponivelTrueAndEmManutencaoFalseOrderByNomeAsc();
    List<Equipamento> findAllByOrderByNomeAsc();
}
