package dev.portfolio.jwt.infra.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Autowired
    FilterChain securityFilter;

    @Bean
    public org.springframework.security.web.SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception{
        return httpSecurity
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/h2-console/**").permitAll()
                        //Somente o ADMIN pode mexer nos usuários
                        .requestMatchers("/usuarios/**").hasRole("ADMIN")
                        //Somente o ADMIN pode listar os usuários.
                        .requestMatchers(HttpMethod.GET, "/usuarios").hasRole("ADMIN")
                        //todos podem ser registrar.
                        .requestMatchers(HttpMethod.POST, "/auth/registrar").permitAll()
                        //Todos podem fazer login.
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        //Todos podem acessar a lista de produtos
                        .requestMatchers(HttpMethod.GET, "/produtos").permitAll()
                        //Somente o ADMIN pode adicionar novos produtos
                        .requestMatchers(HttpMethod.POST, "/produtos").hasRole("ADMIN")
                        //Somente o ADMIN pode atualizar produtos
                        .requestMatchers(HttpMethod.PUT, "/produtos/**").hasRole("ADMIN")
                        //Somente o ADMIN pode deletar produtos
                        .requestMatchers(HttpMethod.DELETE, "/produtos/**").hasRole("ADMIN")
                        //Somente o ADMIN ve todos os pedidos e muda status
                        .requestMatchers(HttpMethod.GET, "/pedidos/todos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/pedidos/*/status").hasRole("ADMIN")
                        //Somente usuarios logados podem fazer pedidos
                        .requestMatchers(HttpMethod.POST,  "/pedidos").hasRole("USUARIO")
                        //Permite retornar os erros
                        .requestMatchers("/error").permitAll()
                        //Permissão para a interface
                        .requestMatchers("/", "/produtos.html", "/index.html", "/pedidos.html", "/css/**", "/js/**", "/img/***").permitAll()
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

