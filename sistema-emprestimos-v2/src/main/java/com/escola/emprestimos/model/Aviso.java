package com.escola.emprestimos.model;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity
public class Aviso {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String titulo;
 @Column(length=2000) public String mensagem;
 public LocalDateTime criado;
 public boolean ativo=true;
 @ManyToOne public Professor autor;
}
