# Backup manual — Windows / MySQL

Use o terminal do MySQL ou o PowerShell. Se `mysqldump` não for reconhecido, abra a pasta `bin` da instalação do MySQL Server (por exemplo `C:\Program Files\MySQL\MySQL Server 8.0\bin`) e use `./mysqldump.exe`. Nunca inclua senhas nos arquivos do projeto.

```powershell
mysqldump -u root -p --single-transaction --no-tablespaces --databases sistema_emprestimos_v2 --result-file=backup-recursos.sql
```

Digite a senha do MySQL quando solicitado. Guarde o SQL em local protegido, fora do repositório, pois contém dados de usuários e hashes de senha. Confira se o arquivo não está vazio. Para validar restauração, use um servidor MySQL de teste isolado: este dump contém o nome do banco de origem e a restauração pode substituir tabelas existentes. Não restaure diretamente sobre dados reais sem backup e autorização.

Para uso institucional, automatizar backups, limitar acesso aos arquivos e testar restauração periodicamente são atividades ainda pendentes.
