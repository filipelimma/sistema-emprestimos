package com.escola.emprestimos;
import com.escola.emprestimos.model.*;
import com.escola.emprestimos.service.Gestao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:tcc2;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","app.admin.password=Inicial123!","app.demo=true"})
@AutoConfigureMockMvc
class FluxoTest {
 @Autowired Gestao g;
 @Autowired MockMvc mvc;
 private Map<String,String[]> m(String... args){Map<String,String[]> m=new HashMap<>();for(int i=0;i<args.length;i+=2)m.put(args[i],new String[]{args[i+1]});return m;}
 private void ac(String usuario,String acao,String... args){g.executar(usuario,acao,m(args));}
 private MockHttpSession entrar(String usuario,String senha)throws Exception{return (MockHttpSession)mvc.perform(post("/login").with(csrf()).param("username",usuario).param("password",senha)).andExpect(status().is3xxRedirection()).andReturn().getRequest().getSession(false);}
 @Test void fluxoCompleto()throws Exception{
  mvc.perform(get("/")).andExpect(status().is3xxRedirection());
  MockHttpSession adm=entrar("admin","Inicial123!");mvc.perform(get("/").session(adm)).andExpect(redirectedUrl("/senha"));
  ac("admin","senha","atual","Inicial123!","nova","AdminNova123!","confirmacao","AdminNova123!");
  adm=entrar("admin","AdminNova123!");
  for(String pagina:List.of("/","/emprestimos","/historico","/agenda","/notificacoes","/admin/cadastros","/admin/ocorrencias","/admin/bloqueios","/admin/avisos","/admin/relatorios"))mvc.perform(get(pagina).session(adm)).andExpect(status().isOk());
  ac("admin","usuario","nome","Professor Teste","login","teste","senha","Temp12345!");
  MockHttpSession prof=entrar("teste","Temp12345!");mvc.perform(get("/emprestimos").session(prof)).andExpect(redirectedUrl("/senha"));
  ac("teste","senha","atual","Temp12345!","nova","Nova12345!","confirmacao","Nova12345!");prof=entrar("teste","Nova12345!");
  mvc.perform(get("/admin/cadastros").session(prof)).andExpect(status().isForbidden());
  mvc.perform(post("/acao/aviso").session(prof)).andExpect(status().isForbidden()); // CSRF
  assertThrows(IllegalArgumentException.class,()->ac("teste","aviso","titulo","x","mensagem","y"));
  String turma=g.todos(Turma.class).get(0).id.toString();
  assertEquals(20,g.estoque("Chromebook",Gestao.agora()).disponiveis());
  assertThrows(IllegalArgumentException.class,()->ac("teste","emprestar","turma",turma,"chr","21","tab","0"));
  ac("teste","emprestar","turma",turma,"chr","5","tab","2");assertEquals(15,g.estoque("Chromebook",Gestao.agora()).disponiveis());
  var e=g.todos(Emprestimo.class).get(0);var itens=g.todos(ItemEmprestimo.class);var chr=itens.stream().filter(i->i.tipo.equals("Chromebook")).findFirst().orElseThrow();var tab=itens.stream().filter(i->i.tipo.equals("Tablet")).findFirst().orElseThrow();
  mvc.perform(get("/devolver/"+e.id).session(prof)).andExpect(status().isOk());
  var dev=m("id",e.id.toString(),"q"+chr.id,"2","q"+tab.id,"0");dev.put("codigo",new String[]{"CHR-01","CHR-01"});dev.put("momento",new String[]{"PRE_EXISTENTE","PRE_EXISTENTE"});dev.put("descricao",new String[]{"Teclado","Tela"});g.executar("teste","devolver",dev);
  assertEquals(16,g.estoque("Chromebook",Gestao.agora()).disponiveis());assertEquals(1,g.estoque("Chromebook",Gestao.agora()).manutencao());
  var ocorrencias=g.todos(Ocorrencia.class);ac("admin","ocorrencia","id",ocorrencias.get(0).id.toString(),"status","RESOLVIDA","solucao","Corrigido");assertEquals(1,g.estoque("Chromebook",Gestao.agora()).manutencao());
  ac("admin","ocorrencia","id",ocorrencias.get(1).id.toString(),"status","RESOLVIDA","solucao","Corrigido");assertEquals(0,g.estoque("Chromebook",Gestao.agora()).manutencao());
  ac("admin","solicitar","id",e.id.toString(),"motivo","Avaliação");assertEquals(3,g.estoque("Chromebook",Gestao.agora()).emprestados());
  ac("teste","devolver","id",e.id.toString(),"q"+chr.id,"3","q"+tab.id,"2");assertEquals(20,g.estoque("Chromebook",Gestao.agora()).disponiveis());
  assertThrows(IllegalArgumentException.class,()->ac("teste","devolver","id",e.id.toString(),"q"+chr.id,"1"));
  String dia=Gestao.agora().toLocalDate().plusDays(1).toString(),lab=g.todos(Laboratorio.class).get(0).id.toString(),horario=g.todos(Horario.class).get(0).id.toString();
  ac("teste","agendar","lab",lab,"turma",turma,"dia",dia,"horario",horario);
  assertThrows(IllegalArgumentException.class,()->ac("teste","agendar","lab",lab,"turma",turma,"dia",dia,"horario",horario));
  assertThrows(IllegalArgumentException.class,()->ac("admin","bloquear-agenda","lab",lab,"dia",dia,"horario",horario,"motivo","Prova"));
  ac("admin","bloquear-agenda","lab",lab,"dia",dia,"horario",horario,"motivo","Prova","cancelarConflitos","on");assertTrue(g.todos(Agendamento.class).stream().anyMatch(a->a.status.equals("CANCELADO")));assertTrue(g.todos(Notificacao.class).stream().anyMatch(n->n.titulo.equals("Agendamento cancelado")));
  ac("admin","bloqueio","tipo","Tablet","todos","on","inicio",dia,"fim",dia,"horaInicio","00:00","horaFim","23:59","motivo","Avaliação");assertEquals(0,g.estoque("Tablet",LocalDate.parse(dia).atTime(12,0)).disponiveis());assertEquals(10,g.estoque("Tablet",LocalDate.parse(dia).plusDays(1).atTime(12,0)).disponiveis());
  ac("admin","aviso","titulo","Comunicado","mensagem","Prova amanhã");mvc.perform(get("/notificacoes").session(prof)).andExpect(status().isOk());
  mvc.perform(get("/agenda").param("dia",dia).session(prof)).andExpect(status().isOk());
  mvc.perform(get("/admin/relatorios/csv").session(adm)).andExpect(status().isOk());
  ac("admin","usuario-ativo","id",g.usuario("teste").id.toString());mvc.perform(get("/").session(prof)).andExpect(redirectedUrl("/login?disabled"));
 }
}
