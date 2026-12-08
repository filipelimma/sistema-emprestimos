package com.escola.emprestimos.model;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
@Entity
public class Professor {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String nome;
 @Column(nullable=false,unique=true) public String login;
 @Column(nullable=false) public String senha;
 public String perfil="PROFESSOR";
 public boolean ativo=true;
 public boolean trocarSenha=true;
}
