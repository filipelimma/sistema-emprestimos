package com.escola.emprestimos.model;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity
public class ItemEmprestimo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Emprestimo emprestimo;
 public String tipo;
 public int quantidade;
 public int devolvidos;
 public int getPendente(){return quantidade-devolvidos;}
}
