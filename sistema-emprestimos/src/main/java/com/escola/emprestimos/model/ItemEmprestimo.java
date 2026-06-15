package com.escola.emprestimos.model;

import jakarta.persistence.*;

@Entity
public class ItemEmprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Emprestimo emprestimo;

    @ManyToOne
    private Equipamento equipamento;

    public ItemEmprestimo() {
    }

    public ItemEmprestimo(Emprestimo emprestimo, Equipamento equipamento) {
        this.emprestimo = emprestimo;
        this.equipamento = equipamento;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public void setEmprestimo(Emprestimo emprestimo) {
        this.emprestimo = emprestimo;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public void setEquipamento(Equipamento equipamento) {
        this.equipamento = equipamento;
    }
}
