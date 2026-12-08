# Roteiro de testes funcionais — TCC 2

Ambiente sugerido: Windows, MySQL local, APP_DEMO=true, banco sistema_emprestimos_v2 separado. Use somente dados fictícios. Resultado esperado não é resultado observado. Preencha a última coluna somente após executar. Faça prints reais e registre data, versão, passos e mensagens de erro. Primeiro execute `mvn test` e fotografe/resguarde o relatório do Maven; os testes automatizados usam H2, não substituem os testes com MySQL.

| ID | Procedimento | Resultado esperado | Resultado observado |
|---|---|---|---|
| CT01 | Abrir o site sem login, entrar como admin e trocar a senha inicial | Redirecionamento ao login e troca obrigatória; novo login funciona | Pendente |
| CT02 | Admin cria Professor Teste, login professor.teste, senha temporária | Cadastro salvo; professor troca a senha antes de acessar módulos | Pendente |
| CT03 | Professor tenta abrir /admin/cadastros diretamente | Acesso negado | Pendente |
| CT04 | Com 20 Chromebooks e 10 tablets, professor empresta 5 Chromebooks e 2 tablets para uma turma | Restam 15 Chromebooks e 8 tablets; professor identificado automaticamente | Pendente |
| CT05 | Tentar empréstimo de 16 Chromebooks quando só há 15 livres | Operação recusada; estoque inalterado | Pendente |
| CT06 | Tentar emprestar zero de ambos | Operação recusada | Pendente |
| CT07 | Devolver 2 dos 5 Chromebooks sem devolver tablets, relatando problema em CHR-01 | Restam 3 Chromebooks e 2 tablets emprestados; 16 Chromebooks disponíveis; 1 em manutenção | Pendente |
| CT08 | Na mesma devolução do CT07, registrar duas ocorrências de CHR-01 (teclado/tela) | Desconto único; dois relatos aparecem no painel | Pendente |
| CT09 | Admin resolve apenas uma das duas ocorrências do CHR-01 | Continua indisponível | Pendente |
| CT10 | Admin resolve a segunda ocorrência | Chromebook volta à disponibilidade; professor recebe aviso | Pendente |
| CT11 | Admin solicita devolução do empréstimo em aberto | Professor recebe notificação; quantidades continuam emprestadas | Pendente |
| CT12 | Professor devolve os 3 Chromebooks e 2 tablets restantes sem ocorrências | Empréstimo encerrado; 20 e 10 disponíveis novamente | Pendente |
| CT13 | Agendar laboratório para amanhã em duas aulas | As duas aulas aparecem reservadas na agenda | Pendente |
| CT14 | Tentar agendar a mesma aula no mesmo laboratório, inclusive em outra conta | Conflito impedido | Pendente |
| CT15 | Admin cria bloqueio na aula já reservada sem confirmar cancelamento | Operação recusada | Pendente |
| CT16 | Admin repete CT15 com confirmação e motivo | Reserva cancelada, horário bloqueado, professor notificado | Pendente |
| CT17 | Professor tenta agendar horário bloqueado | Operação recusada | Pendente |
| CT18 | Admin bloqueia todos os tablets para hoje, com horário que inclui o momento atual | Disponibilidade de tablets fica zero | Pendente |
| CT19 | Tentar emprestar tablets bloqueados | Operação recusada | Pendente |
| CT20 | Cancelar bloqueio do CT18 com motivo | Quantidade disponível restaurada conforme empréstimos/ocorrências | Pendente |
| CT21 | Criar bloqueio futuro, depois consultar disponibilidade atual | Não reduz estoque antes de entrar em vigor; aviso interno recebido | Pendente |
| CT22 | Admin publica aviso geral; professor acessa início | Aviso visível no mural | Pendente |
| CT23 | Professor marca notificações como lidas e entra de novo | Notificações continuam no histórico e não contam como não lidas | Pendente |
| CT24 | Filtrar empréstimos no histórico e exportar CSV como admin | Dados coerentes; CSV abre em planilha | Pendente |
| CT25 | Reiniciar o aplicativo | Dados permanecem no MySQL | Pendente |
| CT26 | Criar professor adicional, emprestar em uma conta e tentar acessar a devolução em outra | Acesso negado; nenhuma alteração | Pendente |
| CT27 | Abrir duas sessões e tentar emprestar simultaneamente toda a disponibilidade do mesmo tipo | Uma operação aceita e a outra recusada; estoque não negativo | Pendente |
| CT28 | Admin desativa a conta do professor e este tenta continuar usando a sessão | Acesso interrompido | Pendente |
| CT29 | Testar backup e restauração em servidor isolado | Dados recuperáveis; não modificar base de produção | Pendente |
| CT30 | Abrir em resolução de celular (F12 no navegador) e registrar empréstimo/retorno | Formulários legíveis e operáveis | Pendente |

**CT07 e CT08:** para testar ambos no mesmo fluxo, adicione duas ocorrências do código CHR-01 na devolução parcial (uma por problema). O saldo esperado pressupõe que não haja outras movimentações ou bloqueios.

**Avaliação com professores (opcional, somente se realmente ocorrer):** convide professores autorizados a realizar empréstimo, devolução e agendamento em ambiente fictício. Registre consentimento institucional quando necessário, quantidade real de participantes, dificuldades observadas e respostas. Caso não seja executada, declare essa limitação na monografia. Não invente dados.

## Evidências para monografia e banca

1. Tela de login e troca de senha (não mostrar senhas digitadas).
2. Cadastros administrativos e painel do professor.
3. Novo empréstimo por quantidade antes e depois da retirada.
4. Devolução parcial com ocorrência; saldo em manutenção; resolução pelo admin.
5. Agenda com horário reservado e bloqueado; aviso de cancelamento na conta do professor.
6. Bloqueio de tablets e tentativa de empréstimo recusada.
7. Histórico, relatório e mural de avisos.
8. Saída real de `mvn test`, matriz de testes manuais preenchida e erros encontrados.

Classificação sugerida: Aprovado / Reprovado / Não executado. Quando reprovado, registre mensagem, passos para reproduzir e evidência. Não altere o estado apenas para parecer aprovado.
