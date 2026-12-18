package br.com.fuctura.biblioteca.sabado.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Regras de acesso.
 * <ul>
 *   <li>Visitante: consulta livros e categorias (painel e API GET).</li>
 *   <li>Admin: cria, edita e exclui (painel e API POST/PUT/DELETE).</li>
 * </ul>
 * Os usuários são de demonstração e ficam em memória; as senhas estão no application.properties.
 */
@Configuration
@EnableWebSecurity
public class SegurancaConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/error").permitAll()
                        .requestMatchers("/h2-console/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/categoria/**", "/livro/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/categoria/**", "/livro/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/categoria/**", "/livro/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/categoria/**", "/livro/**").hasRole("ADMIN")
                        .requestMatchers("/painel/categorias/*/editar", "/painel/livros/*/editar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/painel/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/painel", true)
                        .failureUrl("/login?erro")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?saiu")
                        .permitAll())
                // A API JSON (/categoria e /livro) usa HTTP Basic, sem sessão de navegador, por isso o CSRF não se aplica a ela.
                // O painel web continua com CSRF ativo.
                .httpBasic(Customizer.withDefaults())
                .csrf(csrf -> csrf.ignoringRequestMatchers("/categoria/**", "/livro/**", "/h2-console/**"))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder,
                                                 @Value("${app.demo.admin.usuario}") String adminUsuario,
                                                 @Value("${app.demo.admin.senha}") String adminSenha,
                                                 @Value("${app.demo.visitante.usuario}") String visitanteUsuario,
                                                 @Value("${app.demo.visitante.senha}") String visitanteSenha) {
        UserDetails admin = User.withUsername(adminUsuario)
                .password(encoder.encode(adminSenha))
                .roles("ADMIN")
                .build();
        UserDetails visitante = User.withUsername(visitanteUsuario)
                .password(encoder.encode(visitanteSenha))
                .roles("VISITANTE")
                .build();
        return new InMemoryUserDetailsManager(admin, visitante);
    }
}
