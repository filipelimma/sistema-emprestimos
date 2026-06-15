# Sistema de Controle de Empréstimos

Protótipo funcional para TCC: controle de empréstimos de Chromebooks e tablets em uma escola.

## Tecnologias
- Java 17
- Spring Boot 3
- Thymeleaf
- MySQL
- Bootstrap

## Como rodar

1. Abra o MySQL e garanta que o usuário `root` esteja sem senha.

Caso seu MySQL tenha senha, edite o arquivo:

`src/main/resources/application.properties`

E coloque sua senha na linha:

`spring.datasource.password=SUA_SENHA`

2. Abra a pasta do projeto no VS Code.

3. No terminal, rode:

```bash
mvn spring-boot:run
```

4. Acesse no navegador:

http://localhost:8080

## O que o protótipo faz

- Lista equipamentos cadastrados automaticamente.
- Registra empréstimos para professor e turma.
- Permite selecionar vários equipamentos ao mesmo tempo.
- Lista empréstimos ativos.
- Registra devolução.
- Permite registrar ocorrência individual por equipamento na devolução.
- Mostra histórico de empréstimos.
- Mostra ocorrências registradas.

## Observação

Este protótipo não possui login real, agendamento ou controle completo de usuários, pois o foco é demonstrar o fluxo principal do TCC 1/TCC 2.
