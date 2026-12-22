package inbisStage.gestionale.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import java.util.List;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import inbisStage.gestionale.security.JwtAuthFIlter;
import inbisStage.gestionale.security.JwtService;

@Configuration 
@EnableMethodSecurity
public class SecurityConfig {

    @Bean 
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean public JwtAuthFIlter jwtAuthFIlter(JwtService jwtService){
        return new JwtAuthFIlter(jwtService);
    }
   
    @Bean 
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFIlter jwtAuthFIlter)throws Exception {
      http
      .cors(Customizer.withDefaults())
      .csrf(csrf -> csrf.disable())
      .formLogin(form -> form.disable())
      .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(aut ->aut.requestMatchers("/api/auth/**",  "/swagger-ui/**",
        "/swagger-ui.html",
        "/v3/api-docs/**").permitAll()
      .anyRequest().authenticated()) //abilitare gli endpoint per i soli admin, mettere i preautorized sui metodi 
      .addFilterBefore(jwtAuthFIlter, UsernamePasswordAuthenticationFilter.class);
     return http.build();
    }  

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

    CorsConfiguration configuration = new CorsConfiguration();

    configuration.setAllowedOrigins(
        List.of("http://localhost:4200")
    );

    configuration.setAllowedMethods(
        List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
    );

    configuration.setAllowedHeaders(
        List.of("*")
    );

    configuration.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source =
        new UrlBasedCorsConfigurationSource();

    source.registerCorsConfiguration("/**", configuration);

    return source;
}
}
//.requestMatchers("/api/auth/login")