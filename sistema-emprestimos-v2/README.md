# Recursos Escolares — TCC 2

Evolução do protótipo de empréstimos de tablets e Chromebooks. Java 17+ (compatível em princípio com o JDK 23 já instalado), Spring Boot 3.3.5, Spring Data JPA, Spring Security, BCrypt, MySQL, Thymeleaf, Bootstrap 5.3.6 local, HTML/CSS/JS. O Maven baixa as dependências na primeira execução. Não é necessário instalar Node.js.

## 1. Executar no Windows (PowerShell do VS Code)

Extraia o ZIP em uma pasta nova. Abra `sistema-emprestimos-v2` (a pasta que contém `pom.xml`) no VS Code. Inicie o serviço MySQL e confira `java -version` e `mvn -version`.

No terminal PowerShell, execute (substitua as senhas por valores seus; não compartilhe credenciais reais):

```powershell
$env:DB_USER = 'root'
$env:DB_PASSWORD = 'SUA_SENHA_DO_MYSQL'
$env:ADMIN_PASSWORD = 'EscolhaUmaSenhaTemporaria!'
$env:APP_DEMO = 'true'
mvn spring-boot:run
```

Se o seu MySQL não possui senha, use `$env:DB_PASSWORD = ''`. A aplicação cria `sistema_emprestimos_v2`, não modifica `sistema_emprestimos` do TCC 1 e não importa automaticamente seus registros. O usuário do MySQL precisa de permissão para criar o banco e as tabelas. Se a porta 8080 estiver em uso, feche a aplicação antiga ou use `$env:PORT = '8081'` antes de iniciar.

Abra http://localhost:8080. Login inicial `admin`; senha = o valor que você escolheu em `ADMIN_PASSWORD`. A troca é obrigatória. Depois de alterar a senha, entre novamente com a nova senha. A variável ADMIN_PASSWORD só é usada para criar a conta na primeira execução e não redefine contas existentes.

APP_DEMO=true inclui exemplos apenas quando as tabelas correspondentes estiverem vazias: 20 Chromebooks, 10 tablets, 3 turmas, 1 laboratório e 6 horários de exemplo. Não cria professores fictícios; cadastre um em Cadastros. Para utilização real, inicie uma base nova sem dados de demonstração e com APP_DEMO=false, e cadastre as quantidades, turmas, horários e laboratórios reais. Nunca use o banco com dados de teste em produção. O arquivo application.properties permite sobrescrever DB_URL, DB_USER, DB_PASSWORD e PORT por variáveis de ambiente.

## 2. Fluxos disponíveis no código

- Admin cria, edita, desativa professores e redefine senhas. Professor altera a própria senha; a troca invalida a sessão. Autorização no servidor e CSRF nos formulários.
- Professor seleciona turma e quantidades de Chromebook e/ou tablet. Não seleciona os números dos aparelhos. O administrador pode realizar empréstimo em sua própria conta; não pode se passar por professor.
- Devolução parcial ou total; cadastro de várias ocorrências com código individual do aparelho e momento do problema. Um código com várias ocorrências em aberto é descontado apenas uma vez. O aparelho só volta ao conjunto utilizável quando todas as ocorrências abertas forem encerradas.
- Cadastros individual/em lote, turmas e laboratórios, desativação sem exclusão de registros históricos. Horários configuráveis.
- Agenda semanal com reservas por aula, cancelamentos motivados, bloqueio de uma ou várias datas/aulas, repetição semanal com fim definido. Conflitos de horário rejeitados pelo servidor. Ações de escrita são serializadas por trava pessimista no banco dentro de transações. A agenda permite consultar fins de semana: o administrador define os horários e as datas permitidas pela rotina da escola.
- Bloqueio de materiais por tipo, quantidade ou todos, data e hora; notifica professores. Solicitação de devolução é opcional e não libera equipamento até a devolução efetiva. Se dois bloqueios parciais excederem o estoque, o sistema indica déficit; a administração precisa reconciliar a demanda. 23:59 no campo de término significa até o fim do dia.
- Central de notificações e mural de avisos. Histórico, filtros, relatório CSV de empréstimos, frequência de ocorrências e registro das últimas ações na interface administrativa. Backup manual via MySQL.

## 3. Testes

Execute `mvn test` no terminal. O teste de integração usa H2 em memória **somente durante os testes**, sem usar o banco MySQL real. Ele verifica autenticação, restrições de acesso, estoque, devolução, ocorrências duplicadas, agendamento, notificações e páginas. Em seguida faça os cenários de `ROTEIRO_DE_TESTES.md` no MySQL. Guarde os resultados reais; não considere testes escritos como testes aprovados.

## 4. Backup e limitações

Antes de atualizar o sistema ou mudar a configuração, pare novas operações e faça backup do banco. Veja BACKUP.md. O ZIP original permanece separado. Esta entrega não inclui migração de dados reais, instalação em servidor escolar, testes com professores, ensaios de carga, revisão completa de segurança ou comprovação de compilação. O código foi revisado estaticamente, mas não foi possível baixar dependências ou executar Maven/MySQL no ambiente de geração. A configuração local de MySQL sem TLS é para desenvolvimento; antes de disponibilizar na rede escolar, configure HTTPS, credenciais de banco específicas com privilégio mínimo, cookies seguros, proteção de rede, backups regulares e valide com a instituição. A interface não depende de CDN.

A mudança para empréstimos por quantidade impede identificar o histórico completo de utilização de cada número de aparelho. O histórico individual fica restrito às ocorrências. O sistema não verifica a entrega física nem prova autoria de danos. Bloqueios futuros não garantem disponibilidade física: é necessário devolver equipamentos em uso e resolver ocorrências. Não há agendamento antecipado de empréstimos pelos professores; apenas a sala é agendada. Não há envio de e-mail/WhatsApp; avisos são internos. Há uma única conta ADMIN inicial. O código mantém o escopo central, mas deve ser validado antes de uso real.
