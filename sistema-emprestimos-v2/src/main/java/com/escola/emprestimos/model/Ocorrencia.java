package com.escola.emprestimos.model;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity
public class Ocorrencia {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Emprestimo emprestimo;
 @ManyToOne(optional=false) public Equipamento equipamento;
 public String momento;
 @Column(length=1000) public String descricao;
 public LocalDateTime registro;
 public String status="PENDENTE";
 @Column(length=1000) public String solucao;
 public LocalDateTime encerramento;
 @ManyToOne public Professor responsavel;
}
