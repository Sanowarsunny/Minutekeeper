package com.example.minutekeeper.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain

/**
 * Two "security chains". Spring uses the FIRST one whose matcher fits the URL.
 *
 *  1) API chain  (URLs starting with /api)
 *       - HTTP Basic login: every request carries username + password
 *       - no session, no CSRF token (stateless)
 *       - errors are JSON (401 / 403)
 *
 *  2) WEB chain  (everything else = the pages in the browser)
 *       - login form, session, CSRF token
 *       - errors are HTML pages
 */
@Configuration
class SecurityConfig(
    private val entryPoint: CustomAuthenticationEntryPoint,
    private val accessDeniedHandler: CustomAccessDeniedHandler,
    private val apiEntryPoint: ApiAuthenticationEntryPoint,
    private val apiAccessDeniedHandler: ApiAccessDeniedHandler
) {

    /** BCrypt = one-way hash with salt. Used when registering AND when checking a login. */
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    // ---------------------------- 1) REST API ----------------------------
    @Bean
    @Order(1)
    fun apiFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .securityMatcher("/api/**")
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers(HttpMethod.DELETE, "/api/meetings/*").hasRole("ADMIN")
                    .anyRequest().authenticated()
            }
            .httpBasic { basic -> basic.authenticationEntryPoint(apiEntryPoint) }
            .sessionManagement { s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .csrf { csrf -> csrf.disable() }          // safe here: no cookies/sessions are used
            .exceptionHandling { ex ->
                ex.authenticationEntryPoint(apiEntryPoint)
                    .accessDeniedHandler(apiAccessDeniedHandler)
            }
        return http.build()
    }

    // ---------------------------- 2) WEB PAGES ----------------------------
    @Bean
    @Order(2)
    fun webFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers("/login", "/register", "/error", "/error/**",
                        "/css/**", "/js/**", "/favicon.svg").permitAll()
                    .requestMatchers("/admin/**").hasRole("ADMIN")
                    .requestMatchers("/h2-console/**").hasRole("ADMIN")      // H2 console: admins only
                    .requestMatchers(HttpMethod.POST, "/meetings/*/delete", "/actions/*/delete").hasRole("ADMIN")
                    .anyRequest().authenticated()
            }
            .formLogin { form ->
                form.loginPage("/login")
                    .defaultSuccessUrl("/dashboard")
                    .permitAll()
            }
            // logout is a POST button with a CSRF token (see navbar)
            .logout { logout ->
                logout.logoutSuccessUrl("/login?logout")
                    .permitAll()
            }
            .exceptionHandling { ex ->
                ex.authenticationEntryPoint(entryPoint)         // 401
                    .accessDeniedHandler(accessDeniedHandler)   // 403
            }
            // the H2 console is a page with frames and its own login form
            .csrf { csrf -> csrf.ignoringRequestMatchers("/h2-console/**") }
            .headers { headers -> headers.frameOptions { fo -> fo.sameOrigin() } }
        return http.build()
    }
}
