package com.escola.emprestimos.service;
import com.escola.emprestimos.model.*;
import jakarta.persistence.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.*;
import java.util.*;

@Service
public class Gestao {
 @PersistenceContext EntityManager em;
 private final PasswordEncoder encoder;
 public Gestao(PasswordEncoder encoder){this.encoder=encoder;}
 public static final List<String> TIPOS=List.of("Chromebook","Tablet");
 public static final ZoneId ZONA=ZoneId.of("America/Sao_Paulo");
 public static LocalDateTime agora(){return LocalDateTime.now(ZONA);}
 public <T> List<T> todos(Class<T> c){return em.createQuery("select x from "+c.getSimpleName()+" x order by x.id desc",c).getResultList();}
 public <T> T pegar(Class<T> c,Long id){T x=em.find(c,id);if(x==null)throw new IllegalArgumentException("Registro não encontrado.");return x;}
 public Professor usuario(String login){return em.createQuery("select p from Professor p where p.login=:l",Professor.class).setParameter("l",login).getResultList().stream().findFirst().orElse(null);}
 public boolean admin(Professor p){return p!=null&&"ADMIN".equals(p.perfil);}
 private void exigir(boolean cond,String msg){if(!cond)throw new IllegalArgumentException(msg);}
 private String texto(String s,int max){exigir(s!=null&&!s.isBlank()&&s.trim().length()<=max,"Informe um texto válido (até "+max+" caracteres).");return s.trim();}
 private String login(String s){s=texto(s,80).toLowerCase(Locale.ROOT);exigir(s.matches("[a-z0-9._-]+"),"Login: use letras sem acentos, números, ponto, hífen ou sublinhado.");return s;}
 private String senha(String s){exigir(s!=null&&s.length()>=8&&s.getBytes(java.nio.charset.StandardCharsets.UTF_8).length<=72,"A senha deve ter pelo menos 8 caracteres e até 72 bytes.");return encoder.encode(s);}
 private void trava(){if(em.find(Trava.class,1L,LockModeType.PESSIMISTIC_WRITE)==null)throw new IllegalStateException("Trava de operações não inicializada.");}
 private void log(Professor p,String acao,String detalhe){Auditoria a=new Auditoria();a.autor=p;a.acao=acao;a.detalhe=detalhe;a.momento=agora();em.persist(a);}
 private void notificar(Professor p,String titulo,String msg){Notificacao n=new Notificacao();n.professor=p;n.titulo=titulo;n.mensagem=msg;n.criada=agora();em.persist(n);}
 private boolean aberto(Ocorrencia o){return Set.of("PENDENTE","EM_MANUTENCAO").contains(o.status);}
 public record Estoque(String tipo,int patrimonio,int ativos,int manutencao,int emprestados,int bloqueados,int disponiveis,int deficit){}
 public Estoque estoque(String tipo,LocalDateTime quando){
  int total=0,ativos=0,manut=0,emprestados=0,bloq=0;boolean todos=false;
  var defeitos=new HashSet<Long>();for(var o:todos(Ocorrencia.class))if(aberto(o))defeitos.add(o.equipamento.id);
  for(var e:todos(Equipamento.class))if(tipo.equals(e.tipo)){total++;if(e.ativo){ativos++;if(defeitos.contains(e.id))manut++;}}
  for(var i:todos(ItemEmprestimo.class))if(tipo.equals(i.tipo))emprestados+=i.getPendente();
  for(var b:todos(Bloqueio.class))if(b.ativo&&tipo.equals(b.tipo)&&!quando.toLocalDate().isBefore(b.inicio)&&!quando.toLocalDate().isAfter(b.fim)&&!quando.toLocalTime().isBefore(b.horaInicio)&&(b.horaFim.equals(LocalTime.of(23,59))||quando.toLocalTime().isBefore(b.horaFim))){todos|=b.todos;bloq+=b.quantidade;}
  if(todos)bloq=Math.max(0,ativos-manut);int livre=ativos-manut-emprestados-bloq;
  return new Estoque(tipo,total,ativos,manut,emprestados,bloq,Math.max(0,livre),Math.max(0,-livre));
 }
 public List<Estoque> estoques(){return TIPOS.stream().map(t->estoque(t,agora())).toList();}
 @Transactional public void iniciar(String inicial,boolean demo){
  if(em.find(Trava.class,1L)==null){Trava t=new Trava();t.id=1L;t.nome="operacoes";em.persist(t);em.flush();}
  trava();if(usuario("admin")==null){if(inicial==null||inicial.isBlank())throw new IllegalStateException("Defina ADMIN_PASSWORD antes da primeira execução (mínimo 8 caracteres).");Professor p=new Professor();p.nome="Administrador";p.login="admin";p.senha=senha(inicial);p.perfil="ADMIN";em.persist(p);}
  if(demo&&todos(Turma.class).isEmpty()){for(String nome:List.of("1º A","2º DS","3º DS")){Turma t=new Turma();t.nome=nome;em.persist(t);}}
  if(demo&&todos(Equipamento.class).isEmpty()){for(String tipo:TIPOS)for(int i=1;i<=(tipo.equals("Tablet")?10:20);i++){Equipamento e=new Equipamento();e.tipo=tipo;e.codigo=prefixo(tipo)+String.format("%02d",i);em.persist(e);}}
  if(demo&&todos(Laboratorio.class).isEmpty()){Laboratorio l=new Laboratorio();l.nome="Laboratório de Informática";em.persist(l);}
  if(demo&&todos(Horario.class).isEmpty()){for(int i=0;i<6;i++){Horario h=new Horario();h.turno="Manhã";h.nome=(i+1)+"ª aula";h.inicio=LocalTime.of(7,30).plusMinutes(50L*i+(i>=3?15:0));h.fim=h.inicio.plusMinutes(50);em.persist(h);}}
 }
 private String prefixo(String tipo){return tipo.equals("Tablet")?"TAB-":"CHR-";}
 private String tipo(String t){exigir(TIPOS.contains(t),"Tipo de equipamento inválido.");return t;}
 private Long id(Map<String,String[]> m,String k){return Long.valueOf(v(m,k));}
 private String v(Map<String,String[]> m,String k){String[] a=m.get(k);return a==null||a.length==0?"":a[0];}
 private String[] vals(Map<String,String[]> m,String k){return m.getOrDefault(k,new String[0]);}
 private int num(Map<String,String[]> m,String k){String s=v(m,k);return s.isBlank()?0:Integer.parseInt(s);}
 private LocalDate data(Map<String,String[]> m,String k){return LocalDate.parse(v(m,k));}
 private LocalTime hora(Map<String,String[]> m,String k){return LocalTime.parse(v(m,k));}
 private boolean marcado(Map<String,String[]> m,String k){return m.containsKey(k);}
 private void dono(Professor p,Emprestimo e){exigir(admin(p)||Objects.equals(p.id,e.professor.id),"Empréstimo não autorizado.");}
 private void cancela(Agendamento a,Professor p,String motivo){exigir(a.status.equals("ATIVO"),"Agendamento já encerrado.");a.status="CANCELADO";a.cancelamento=motivo;a.canceladoPor=p;a.canceladoEm=agora();if(!a.bloqueio&&!Objects.equals(a.professor.id,p.id))notificar(a.professor,"Agendamento cancelado",a.laboratorio.nome+" — "+a.dia+" "+a.inicio+". Motivo: "+motivo);log(p,"CANCELAR_AGENDA","#"+a.id+" — "+motivo);}
 private void solicitar(Professor p,Emprestimo e,String motivo){exigir(e.devolucao==null,"Empréstimo já devolvido.");e.solicitada=true;e.motivoSolicitacao=motivo;notificar(e.professor,"Devolução solicitada","Empréstimo #"+e.id+". Motivo: "+motivo);log(p,"SOLICITAR_DEVOLUCAO","#"+e.id+" — "+motivo);}
 @Transactional public void executar(String login,String acao,Map<String,String[]> m){
  trava();Professor p=usuario(login);exigir(p!=null&&p.ativo,"Conta indisponível.");exigir(!p.trocarSenha||acao.equals("senha"),"Altere sua senha antes de continuar.");
  if(Set.of("usuario","usuario-editar","usuario-reset","usuario-ativo","turma","turma-editar","equipamento","equipamento-ativo","laboratorio","laboratorio-editar","horario","horario-ativo","bloquear-agenda","bloqueio","bloqueio-cancelar","solicitar","ocorrencia","aviso","aviso-ativo").contains(acao))exigir(admin(p),"Ação exclusiva da administração.");
  switch(acao){
   case "senha" -> {exigir(encoder.matches(v(m,"atual"),p.senha),"Senha atual incorreta.");exigir(v(m,"nova").equals(v(m,"confirmacao")),"As senhas não conferem.");exigir(!encoder.matches(v(m,"nova"),p.senha),"Escolha uma senha diferente.");p.senha=senha(v(m,"nova"));p.trocarSenha=false;log(p,"ALTERAR_SENHA",p.login);}
   case "usuario" -> {Professor u=new Professor();u.nome=texto(v(m,"nome"),150);u.login=login(v(m,"login"));exigir(usuario(u.login)==null,"Login já cadastrado.");u.senha=senha(v(m,"senha"));em.persist(u);log(p,"CADASTRAR_PROFESSOR",u.login);}
   case "usuario-editar" -> {Professor u=pegar(Professor.class,id(m,"id"));exigir(!admin(u),"Conta administrativa protegida.");u.nome=texto(v(m,"nome"),150);log(p,"EDITAR_PROFESSOR",u.login);}
   case "usuario-reset" -> {Professor u=pegar(Professor.class,id(m,"id"));exigir(!admin(u),"Conta administrativa protegida.");u.senha=senha(v(m,"senha"));u.trocarSenha=true;notificar(u,"Senha redefinida","Sua senha foi redefinida pela administração.");log(p,"REDEFINIR_SENHA",u.login);}
   case "usuario-ativo" -> {Professor u=pegar(Professor.class,id(m,"id"));exigir(!admin(u),"Conta administrativa protegida.");u.ativo=!u.ativo;log(p,"ALTERAR_ACESSO",u.login+" ativo="+u.ativo);}
   case "turma" -> {Turma t=new Turma();t.nome=texto(v(m,"nome"),100);exigir(todos(Turma.class).stream().noneMatch(x->x.nome.equalsIgnoreCase(t.nome)),"Turma já existe.");em.persist(t);log(p,"CADASTRAR_TURMA",t.nome);}
   case "turma-editar" -> {Turma t=pegar(Turma.class,id(m,"id"));String nome=texto(v(m,"nome"),100);exigir(todos(Turma.class).stream().noneMatch(x->!x.id.equals(t.id)&&x.nome.equalsIgnoreCase(nome)),"Turma já existe.");t.nome=nome;t.ativo=marcado(m,"ativo");log(p,"EDITAR_TURMA",t.nome);}
   case "equipamento" -> {String t=tipo(v(m,"tipo"));int de=num(m,"de"),ate=num(m,"ate");exigir(de>=1&&ate>=de&&ate<=9999&&ate-de<=499,"Intervalo inválido (até 500 por vez).");Set<String> existentes=new HashSet<>();for(var e:todos(Equipamento.class))existentes.add(e.codigo);for(int i=de;i<=ate;i++){String codigo=prefixo(t)+String.format("%02d",i);exigir(!existentes.contains(codigo),"Código já cadastrado: "+codigo);Equipamento e=new Equipamento();e.codigo=codigo;e.tipo=t;em.persist(e);}log(p,"CADASTRAR_EQUIPAMENTOS",t+" "+de+"–"+ate);}
   case "equipamento-ativo" -> {Equipamento e=pegar(Equipamento.class,id(m,"id"));exigir(estoque(e.tipo,agora()).emprestados()==0,"Aguarde a devolução de todos os equipamentos deste tipo para alterar o patrimônio.");e.ativo=!e.ativo;log(p,"ALTERAR_EQUIPAMENTO",e.codigo+" ativo="+e.ativo);}
   case "emprestar" -> {Turma t=pegar(Turma.class,id(m,"turma"));exigir(t.ativo,"Turma inativa.");int chr=num(m,"chr"),tab=num(m,"tab");exigir(chr>=0&&tab>=0&&(long)chr+tab>0,"Informe pelo menos um equipamento.");exigir(chr<=estoque("Chromebook",agora()).disponiveis()&&tab<=estoque("Tablet",agora()).disponiveis(),"Quantidade superior à disponibilidade atual. Atualize a página.");Emprestimo e=new Emprestimo();e.professor=p;e.turma=t;e.retirada=agora();em.persist(e);int[] qs={chr,tab};for(int i=0;i<2;i++)if(qs[i]>0){ItemEmprestimo it=new ItemEmprestimo();it.emprestimo=e;it.tipo=TIPOS.get(i);it.quantidade=qs[i];em.persist(it);}log(p,"EMPRESTIMO","#"+e.id);}
   case "devolver" -> {Emprestimo e=pegar(Emprestimo.class,id(m,"id"));dono(p,e);exigir(e.devolucao==null,"Empréstimo já finalizado.");Map<String,Integer> retorno=new HashMap<>();int soma=0;for(var it:e.itens){int q=num(m,"q"+it.id);exigir(q>=0&&q<=it.getPendente(),"Quantidade de devolução inválida.");retorno.put(it.tipo,q);soma+=q;}exigir(soma>0,"Informe ao menos um equipamento devolvido.");String[] cod=vals(m,"codigo"),mom=vals(m,"momento"),desc=vals(m,"descricao");exigir(cod.length==mom.length&&cod.length==desc.length,"Ocorrências inválidas.");Map<String,Set<Long>> novos=new HashMap<>();for(int k=0;k<cod.length;k++){if(cod[k].isBlank()&&desc[k].isBlank())continue;String codigo=texto(cod[k],50).toUpperCase(Locale.ROOT);Equipamento eq=todos(Equipamento.class).stream().filter(x->x.codigo.equals(codigo)&&x.ativo).findFirst().orElseThrow(()->new IllegalArgumentException("Equipamento não encontrado ou inativo: "+codigo));exigir(Set.of("PRE_EXISTENTE","DURANTE_AULA").contains(mom[k]),"Momento inválido.");exigir(retorno.getOrDefault(eq.tipo,0)>0,"Ocorrência deve corresponder a um tipo devolvido.");Set<Long> s=novos.computeIfAbsent(eq.tipo,x->new HashSet<>());s.add(eq.id);exigir(s.size()<=retorno.get(eq.tipo),"Mais equipamentos com ocorrência do que unidades devolvidas.");Ocorrencia o=new Ocorrencia();o.emprestimo=e;o.equipamento=eq;o.momento=mom[k];o.descricao=texto(desc[k],1000);o.registro=agora();em.persist(o);}for(var it:e.itens)it.devolvidos+=retorno.get(it.tipo);if(e.itens.stream().allMatch(x->x.getPendente()==0)){e.devolucao=agora();e.solicitada=false;}log(p,"DEVOLUCAO","#"+e.id+" unidades="+soma);}
   case "solicitar" -> solicitar(p,pegar(Emprestimo.class,id(m,"id")),texto(v(m,"motivo"),1000));
   case "ocorrencia" -> {Ocorrencia o=pegar(Ocorrencia.class,id(m,"id"));exigir(aberto(o),"Ocorrência encerrada.");String status=v(m,"status");exigir(Set.of("EM_MANUTENCAO","RESOLVIDA","IMPROCEDENTE").contains(status),"Status inválido.");o.status=status;o.solucao=texto(v(m,"solucao"),1000);o.responsavel=p;if(!aberto(o)){o.encerramento=agora();notificar(o.emprestimo.professor,"Ocorrência encerrada",o.equipamento.codigo+" — "+o.solucao);}log(p,"ATUALIZAR_OCORRENCIA","#"+o.id+" "+status);}
   case "laboratorio" -> {Laboratorio l=new Laboratorio();l.nome=texto(v(m,"nome"),100);exigir(todos(Laboratorio.class).stream().noneMatch(x->x.nome.equalsIgnoreCase(l.nome)),"Laboratório já existe.");em.persist(l);log(p,"CADASTRAR_LAB",l.nome);}
   case "laboratorio-editar" -> {Laboratorio l=pegar(Laboratorio.class,id(m,"id"));String nome=texto(v(m,"nome"),100);exigir(todos(Laboratorio.class).stream().noneMatch(x->!x.id.equals(l.id)&&x.nome.equalsIgnoreCase(nome)),"Laboratório já existe.");l.nome=nome;l.ativo=marcado(m,"ativo");if(!l.ativo)for(var a:todos(Agendamento.class))if(a.laboratorio.id.equals(l.id)&&a.status.equals("ATIVO")&&LocalDateTime.of(a.dia,a.fim).isAfter(agora()))cancela(a,p,"Laboratório desativado");log(p,"EDITAR_LAB",l.nome);}
   case "horario" -> {Horario h=new Horario();h.turno=texto(v(m,"turno"),50);h.nome=texto(v(m,"nome"),50);h.inicio=hora(m,"inicio");h.fim=hora(m,"fim");exigir(h.inicio.isBefore(h.fim),"Horário inválido.");exigir(todos(Horario.class).stream().noneMatch(x->x.ativo&&x.inicio.isBefore(h.fim)&&h.inicio.isBefore(x.fim)),"Horário sobreposto a uma aula já cadastrada.");em.persist(h);log(p,"CADASTRAR_HORARIO",h.turno+" "+h.nome);}
   case "horario-ativo" -> {Horario h=pegar(Horario.class,id(m,"id"));if(!h.ativo)exigir(todos(Horario.class).stream().noneMatch(x->x.ativo&&!x.id.equals(h.id)&&x.inicio.isBefore(h.fim)&&h.inicio.isBefore(x.fim)),"Horário sobreposto.");h.ativo=!h.ativo;log(p,"ALTERAR_HORARIO",h.nome+" ativo="+h.ativo);}
   case "agendar","bloquear-agenda" -> {boolean bloqueio=acao.equals("bloquear-agenda");Laboratorio lab=pegar(Laboratorio.class,id(m,"lab"));exigir(lab.ativo,"Laboratório inativo.");Turma t=bloqueio?null:pegar(Turma.class,id(m,"turma"));exigir(bloqueio||t.ativo,"Turma inativa.");LocalDate dia=data(m,"dia"),fim=bloqueio&&!v(m,"fim").isBlank()?data(m,"fim"):dia;exigir(!dia.isBefore(agora().toLocalDate())&&!fim.isBefore(dia)&&!fim.isAfter(dia.plusDays(90)),"Intervalo inválido (até 90 dias).");String motivo=bloqueio?texto(v(m,"motivo"),1000):"Aula";Set<Long> ids=new LinkedHashSet<>();for(String s:vals(m,"horario"))ids.add(Long.valueOf(s));if(bloqueio&&marcado(m,"todos"))for(var h:todos(Horario.class))if(h.ativo)ids.add(h.id);exigir(!ids.isEmpty(),"Selecione ao menos uma aula.");boolean recorrente=bloqueio&&marcado(m,"semanal");int criados=0;for(LocalDate d=dia;!d.isAfter(fim);d=d.plusDays(recorrente?7:1))for(Long hid:ids){Horario h=pegar(Horario.class,hid);exigir(h.ativo,"Horário inativo.");if(!LocalDateTime.of(d,h.inicio).isAfter(agora())){if(bloqueio)continue;throw new IllegalArgumentException("Horário já iniciado.");}for(var a:todos(Agendamento.class))if(a.status.equals("ATIVO")&&a.laboratorio.id.equals(lab.id)&&a.dia.equals(d)&&a.inicio.isBefore(h.fim)&&h.inicio.isBefore(a.fim)){exigir(bloqueio&&!a.bloqueio&&marcado(m,"cancelarConflitos"),"Conflito no dia "+d+" às "+h.inicio+". Para substituir reserva de professor, confirme o cancelamento.");cancela(a,p,motivo);}Agendamento a=new Agendamento();a.laboratorio=lab;a.professor=p;a.turma=t;a.horario=h;a.dia=d;a.inicio=h.inicio;a.fim=h.fim;a.bloqueio=bloqueio;a.motivo=motivo;em.persist(a);criados++;}exigir(criados>0,"Nenhum horário futuro selecionado.");log(p,bloqueio?"BLOQUEAR_LAB":"AGENDAR_LAB",lab.nome+" "+dia+" a "+fim+" — "+motivo);}
   case "cancelar-agenda" -> {Agendamento a=pegar(Agendamento.class,id(m,"id"));exigir(admin(p)||(!a.bloqueio&&a.professor.id.equals(p.id)),"Cancelamento não autorizado.");exigir(LocalDateTime.of(a.dia,a.fim).isAfter(agora()),"Horário já encerrado.");cancela(a,p,texto(v(m,"motivo"),1000));}
   case "bloqueio" -> {Bloqueio b=new Bloqueio();b.tipo=tipo(v(m,"tipo"));b.todos=marcado(m,"todos");b.quantidade=b.todos?0:num(m,"quantidade");exigir(b.todos||b.quantidade>0&&b.quantidade<=estoque(b.tipo,agora()).ativos(),"Quantidade de bloqueio inválida.");b.inicio=data(m,"inicio");b.fim=data(m,"fim");b.horaInicio=hora(m,"horaInicio");b.horaFim=hora(m,"horaFim");exigir(!b.inicio.isBefore(agora().toLocalDate())&&!b.fim.isBefore(b.inicio)&&b.horaInicio.isBefore(b.horaFim)&&LocalDateTime.of(b.fim,b.horaFim).isAfter(agora()),"Período inválido.");b.motivo=texto(v(m,"motivo"),1000);b.autor=p;em.persist(b);for(var u:todos(Professor.class))if(u.ativo&&!admin(u))notificar(u,"Bloqueio de equipamentos",b.tipo+" — "+(b.todos?"todos":b.quantidade)+" — "+b.inicio+" a "+b.fim+", "+b.horaInicio+"–"+b.horaFim+". Motivo: "+b.motivo);if(marcado(m,"solicitar"))for(var e:todos(Emprestimo.class))if(e.devolucao==null&&e.itens.stream().anyMatch(i->i.tipo.equals(b.tipo)&&i.getPendente()>0))solicitar(p,e,b.motivo);log(p,"BLOQUEAR_MATERIAL",b.tipo+" "+b.motivo);}
   case "bloqueio-cancelar" -> {Bloqueio b=pegar(Bloqueio.class,id(m,"id"));exigir(b.ativo,"Bloqueio já cancelado.");String motivo=texto(v(m,"motivo"),1000);b.ativo=false;for(var u:todos(Professor.class))if(u.ativo&&!admin(u))notificar(u,"Bloqueio cancelado",b.tipo+" — "+motivo);log(p,"CANCELAR_BLOQUEIO",b.tipo+" "+motivo);}
   case "notificacao" -> {Notificacao n=pegar(Notificacao.class,id(m,"id"));exigir(n.professor.id.equals(p.id),"Notificação não autorizada.");n.lida=true;}
   case "notificacoes" -> {for(var n:todos(Notificacao.class))if(n.professor.id.equals(p.id))n.lida=true;}
   case "aviso" -> {Aviso a=new Aviso();a.titulo=texto(v(m,"titulo"),150);a.mensagem=texto(v(m,"mensagem"),2000);a.criado=agora();a.autor=p;em.persist(a);log(p,"PUBLICAR_AVISO",a.titulo);}
   case "aviso-ativo" -> {Aviso a=pegar(Aviso.class,id(m,"id"));a.ativo=!a.ativo;log(p,"ALTERAR_AVISO",a.titulo);}
   default -> throw new IllegalArgumentException("Ação inválida.");
  }
 }
}
