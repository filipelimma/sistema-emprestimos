package com.escola.emprestimos.model;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity
public class Agendamento {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Laboratorio laboratorio;
 @ManyToOne(optional=false) public Professor professor;
 @ManyToOne public Turma turma;
 @ManyToOne(optional=false) public Horario horario;
 public LocalDate dia;
 public LocalTime inicio;
 public LocalTime fim;
 public String status="ATIVO";
 public boolean bloqueio=false;
 @Column(length=1000) public String motivo;
 @Column(length=1000) public String cancelamento;
 @ManyToOne public Professor canceladoPor;
 public LocalDateTime canceladoEm;
}
