package com.escola.emprestimos.model;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity
public class Notificacao {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Professor professor;
 public String titulo;
 @Column(length=2000) public String mensagem;
 public LocalDateTime criada;
 public boolean lida=false;
}
