package com.escola.emprestimos.config;
import com.escola.emprestimos.service.Gestao;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

@Configuration
public class Seguranca {
 @Bean PasswordEncoder encoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService detalhes(Gestao g){return login->{var p=g.usuario(login.toLowerCase(java.util.Locale.ROOT));if(p==null)throw new UsernameNotFoundException("Conta inválida");return User.withUsername(p.login).password(p.senha).roles(p.perfil).disabled(!p.ativo).build();};}
 @Bean CommandLineRunner dados(Gestao g,@Value("${app.admin.password}") String senha,@Value("${app.demo}") boolean demo){return args->g.iniciar(senha,demo);}
 @Bean SecurityFilterChain filtros(HttpSecurity http,Gestao g)throws Exception{
  http.authorizeHttpRequests(a->a.requestMatchers("/login","/css/**","/js/**","/error").permitAll().requestMatchers("/admin/**").hasRole("ADMIN").anyRequest().authenticated())
   .formLogin(f->f.loginPage("/login").successHandler((req,res,auth)->{var p=g.usuario(auth.getName());req.getSession().setAttribute("credencial",p.senha);res.sendRedirect(req.getContextPath()+"/");}).permitAll())
   .logout(l->l.logoutSuccessUrl("/login?logout"))
   .addFilterAfter(new OncePerRequestFilter(){@Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
    var a=SecurityContextHolder.getContext().getAuthentication();String path=req.getRequestURI().substring(req.getContextPath().length());
    if(a!=null&&a.isAuthenticated()&&!(a instanceof org.springframework.security.authentication.AnonymousAuthenticationToken)){
     var p=g.usuario(a.getName());if(p==null||!p.ativo||req.getSession(false)==null||!java.util.Objects.equals(req.getSession(false).getAttribute("credencial"),p.senha)){SecurityContextHolder.clearContext();if(req.getSession(false)!=null)req.getSession(false).invalidate();res.sendRedirect(req.getContextPath()+"/login?disabled");return;}
     if(p.trocarSenha&&!java.util.Set.of("/senha","/acao/senha","/logout","/login","/error").contains(path)&&!path.startsWith("/css/")&&!path.startsWith("/js/")){res.sendRedirect(req.getContextPath()+"/senha");return;}
    }chain.doFilter(req,res);
   }},UsernamePasswordAuthenticationFilter.class);
  return http.build();
 }
}
