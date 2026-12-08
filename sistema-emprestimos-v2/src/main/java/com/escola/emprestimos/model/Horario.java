package com.escola.emprestimos.model;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity
public class Horario {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String turno;
 public String nome;
 public LocalTime inicio;
 public LocalTime fim;
 public boolean ativo=true;
}
