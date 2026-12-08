# Sistema de Controle de Empréstimos de Materiais

Projeto desenvolvido como Trabalho de Conclusão de Curso em Engenharia de Computação da UTFPR: controle de empréstimos de Chromebooks e tablets em uma escola da rede estadual do Paraná.

## Versões

- [TCC 2 — Recursos Escolares (versão 2.0)](sistema-emprestimos-v2/): versão desenvolvida e avaliada na etapa final do trabalho. Consulte as [instruções de instalação e execução local](sistema-emprestimos-v2/README.md), o [roteiro de testes](sistema-emprestimos-v2/ROTEIRO_DE_TESTES.md) e as [orientações de backup](sistema-emprestimos-v2/BACKUP.md).
- [TCC 1 — protótipo original](sistema-emprestimos/): primeira versão, preservada para consulta histórica.

## Funcionalidades da versão 2

- Autenticação, perfis de professor e administrador e troca de senha.
- Empréstimos por quantidade, devoluções parciais e totais e registro individual de ocorrências.
- Controle de disponibilidade e manutenção dos equipamentos.
- Agenda de laboratórios, bloqueios administrativos, notificações e avisos.
- Histórico e relatórios com exportação CSV.

## Tecnologias

Java 17+, Maven, Spring Boot, Spring Data JPA, Spring Security, MySQL, Thymeleaf e Bootstrap. Testes de integração com JUnit, MockMvc e H2 em memória.

## Execução e escopo

O código-fonte está disponível para consulta e execução local. Esta publicação não representa hospedagem online nem implantação institucional. Configure as credenciais usando variáveis de ambiente, conforme o README de cada versão. Não publique senhas, arquivos de banco de dados ou informações reais de usuários.

A versão 2 foi publicada a partir do pacote original do projeto, sem mudanças funcionais. A documentação interna preserva o roteiro e as observações da entrega inicial; os resultados dos testes posteriormente executados constam na monografia.
