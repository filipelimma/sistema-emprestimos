package com.escola.emprestimos.model;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity
public class Emprestimo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Professor professor;
 @ManyToOne(optional=false) public Turma turma;
 public LocalDateTime retirada;
 public LocalDateTime devolucao;
 public boolean solicitada=false;
 @Column(length=1000) public String motivoSolicitacao;
 @OneToMany(mappedBy="emprestimo") @OrderBy("id") public List<ItemEmprestimo> itens=new ArrayList<>();
}
