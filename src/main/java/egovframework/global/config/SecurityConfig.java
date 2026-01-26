package egovframework.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // 테스트를 위해 CSRF 해제
            .authorizeHttpRequests(auth -> auth
                                               .requestMatchers("/housing/**")
                                               .permitAll() // /housing으로 시작하는 모든 요청 허용
                                               .anyRequest().authenticated() // 그 외 요청은 인증 필요
            )
            .httpBasic(withDefaults()); // 혹은 formLogin().disable() 등 설정

        return http.build();
    }
}
