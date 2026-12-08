package com.escola.emprestimos.model;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity
public class Auditoria {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne public Professor autor;
 public String acao;
 @Column(length=2000) public String detalhe;
 public LocalDateTime momento;
}
