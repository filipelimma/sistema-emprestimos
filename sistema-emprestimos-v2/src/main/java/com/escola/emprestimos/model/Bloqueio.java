package com.escola.emprestimos.model;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity
public class Bloqueio {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String tipo;
 public int quantidade;
 public boolean todos;
 public LocalDate inicio;
 public LocalDate fim;
 public LocalTime horaInicio;
 public LocalTime horaFim;
 @Column(length=1000) public String motivo;
 public boolean ativo=true;
 @ManyToOne public Professor autor;
}
