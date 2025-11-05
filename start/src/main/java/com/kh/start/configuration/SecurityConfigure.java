package com.kh.start.configuration;
import java.util.Arrays;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
// CORS 관련
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
// 사용자 정의 필터
import com.kh.start.configuration.filter.JwtFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfigure {

	private final JwtFilter jwtFilter;
	// 우리의 문제점 : 시큐리티의 formLogin필터가 자꾸만 인증이 안됐다고 회원가입도 못하게 함
	// 해결방법 : form로그인 안쓸래 하고 filterChain을 빈으로 등록
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
		// return httpSecurity.formLogin().disable().build();
		/*
		return httpSecurity.formLogin(new Customizer<FormLoginConfigurer<HttpSecurity>>() {
			@Override
			public void customize(FormLoginConfigurer<HttpSecurity> t) {
				t.disable();
			}
		}).build();
		*/
		// formLogin 필터를 사용안함으로써 401은 지나갔는데 ==> 403이 뜸
		// CSRF(Cross-Site Request Forgery)필터가 튀어나옴
		// <img src="http://www.naver.com" />
		
		// Example ) 회원가입, 로그인 => 누구나 다 할 수 있어야 함
		//			 회원정보수정, 회원탈퇴 => 로그인된 사용자만 할 수 있어야함
		
		return httpSecurity.formLogin(AbstractHttpConfigurer::disable).csrf(AbstractHttpConfigurer::disable)
				.csrf(AbstractHttpConfigurer::disable).cors(Customizer.withDefaults())
							.authorizeHttpRequests(requests -> {
						requests.requestMatchers(HttpMethod.POST, "/auth/login", "/members", "/auth/refresh").permitAll();
						requests.requestMatchers(HttpMethod.PUT, "/members", "/boards/**").authenticated();
						requests.requestMatchers(HttpMethod.DELETE, "/members", "/boards/**").authenticated();
						requests.requestMatchers(HttpMethod.POST, "/boards", "/comments").authenticated();
						requests.requestMatchers(HttpMethod.GET, "/boards/**", "/comments", "/uploads/**").permitAll();
						requests.requestMatchers("/admin/**").hasRole("ADMIN");
						
				})
				/*
				 * sessionManagement : 세션을 어떻게 관리할 것인지 지정
				 * sessionCreatePolicy : 세션 사용정책을 설정
				 */
				.sessionManagement(manager -> 
					manager.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
				.build();
		}
	
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
	    CorsConfiguration configuration = new CorsConfiguration();
	    configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
	    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
	    configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type")); //  오타 수정 (Authoriztion → Authorization)
	    configuration.setAllowCredentials(true);// 혹시나 나중에 추가 할경우 ip(domain)등을 추가 해주면 된다.
	    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
	    source.registerCorsConfiguration("/**", configuration);
	    return source;// 리액트 단에서 보내는 요청 여기서 다 받음
	}// 이거를 filterChain 포함필요
	
	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
		
		return authConfig.getAuthenticationManager();
	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
		
	}
	
	
}
