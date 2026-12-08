package com.escola.emprestimos.model;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity
public class Laboratorio {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true) public String nome;
 public boolean ativo=true;
}
