package pl.lodz.uni.biobank.foam.app;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.server.CookieSameSiteSupplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.GlobalAuthenticationConfigurerAdapter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import pl.lodz.uni.biobank.foam.app.authentication.JwtFilter;
import pl.lodz.uni.biobank.foam.app.authentication.MyBasicAuthenticationEntryPoint;

import java.util.Arrays;
import java.util.Collections;

import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration extends GlobalAuthenticationConfigurerAdapter {
    private static final String[] WHITE_LIST_URL = {"/api/auth/**"};

    private final JwtFilter jwtFilter;
    private final AuthenticationProvider authenticationProvider;
    private final MyBasicAuthenticationEntryPoint entryPoint;

    @Value("${application.allowed-origins}")
    private String[] allowedOrigins;

    public SecurityConfiguration(JwtFilter jwtFilter, AuthenticationProvider authenticationProvider, MyBasicAuthenticationEntryPoint entryPoint) {
        this.jwtFilter = jwtFilter;
        this.authenticationProvider = authenticationProvider;
        this.entryPoint = entryPoint;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(a ->
                        a.requestMatchers(WHITE_LIST_URL)
                                .permitAll()
                                .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .cors(c -> c.configurationSource(corsConfigurationSource()))
                .exceptionHandling(h-> h.authenticationEntryPoint(entryPoint));
        // Sign-out is handled entirely by AuthController#signOut, which expires the JWT cookies.
        // Registering http.logout(...) here would install a LogoutFilter that intercepts
        // POST /api/auth/sign-out before it reaches the controller, making that logic dead code
        // and leaving the token/refreshToken cookies in place after "logging out".

        return http.build();
    }


    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(allowedOrigins));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "OPTIONS"));
        configuration.setAllowedHeaders(Collections.singletonList("*"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Marks the authentication cookies as SameSite=Strict so the browser does not attach them to
     * cross-site requests. Combined with the restrictive CORS policy this mitigates CSRF against the
     * cookie-authenticated, state-changing API endpoints.
     */
    @Bean
    public CookieSameSiteSupplier authCookiesSameSiteSupplier() {
        return CookieSameSiteSupplier.ofStrict().whenHasNameMatching("token|refreshToken");
    }

}
