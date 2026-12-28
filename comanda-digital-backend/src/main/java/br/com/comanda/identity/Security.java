package br.com.comanda.identity;

import br.com.comanda.shared.Errors;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

@Configuration
class Security {
    private static final String UUID_PATH="[a-fA-F0-9]{8}(?:-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}";
    private static final java.util.regex.Pattern ORDER_PATH=java.util.regex.Pattern.compile(
            "/orders(?:/(?:tables|categories|products|ready-items|"+UUID_PATH+"(?:/(?:closing|reopen|cancel|batches|payments))?|items/"+
            UUID_PATH+"/deliver))?|/kitchen/items(?:/"+UUID_PATH+"/advance)?");

    private static Errors.Problem operationPath(HttpServletRequest request) {
        String path=request.getRequestURI();
        if (!ORDER_PATH.matcher(path).matches()) return new Errors.Problem("NOT_FOUND","Rota desconhecida.",null);
        boolean collection=path.equals("/orders");
        boolean command=path.matches(".*/(closing|reopen|cancel|batches|payments|advance|deliver)");
        if (request.getMethod().equals("GET") && !command || request.getMethod().equals("POST") && (collection||command))
            return null;
        return new Errors.Problem("METHOD_NOT_ALLOWED","Método não permitido.",null);
    }

    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder(11);
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http, Tokens tokens, ObjectMapper mapper) throws Exception {
        // A API aceita apenas Bearer. A validação de origem do cookie ocorre no BFF.
        return http.csrf(c -> c.disable()).logout(c -> c.disable()).requestCache(c -> c.disable())
                .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new Bearer(tokens, mapper), AnonymousAuthenticationFilter.class)
                .authorizeHttpRequests(c -> c
                        .requestMatchers(HttpMethod.GET, "/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/me").authenticated()
                        .requestMatchers(HttpMethod.POST, "/auth/change-password", "/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.GET, "/admin/summary", "/admin/tenants").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/admin/tenants").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/admin/tenants/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/admin/tenants/{id}/status").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/store/settings").hasRole("OWNER")
                        .requestMatchers(HttpMethod.GET, "/store/settings", "/store/{resource:team|tables|categories|products}",
                                "/store/{resource:team|tables|categories|products}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.POST, "/store/{resource:team|tables|categories|products}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/store/{resource:team|tables|categories|products}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/store/{resource:team|tables|categories|products}/{id}/status").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.GET,"/orders/tables","/orders/categories","/orders/products","/orders/ready-items")
                            .hasAnyRole("OWNER","MANAGER","WAITER")
                        .requestMatchers(HttpMethod.GET,"/orders","/orders/{id:[a-fA-F0-9-]+}")
                            .hasAnyRole("OWNER","MANAGER","WAITER","CASHIER")
                        .requestMatchers(HttpMethod.POST,"/orders","/orders/{id}/batches","/orders/{id}/cancel","/orders/items/{id}/deliver")
                            .hasAnyRole("OWNER","MANAGER","WAITER")
                        .requestMatchers(HttpMethod.POST,"/orders/{id}/closing","/orders/{id}/reopen")
                            .hasAnyRole("OWNER","MANAGER","WAITER","CASHIER")
                        .requestMatchers(HttpMethod.POST,"/orders/{id}/payments").hasAnyRole("OWNER","MANAGER","CASHIER")
                        .requestMatchers(HttpMethod.GET,"/kitchen/items").hasAnyRole("OWNER","MANAGER","KITCHEN")
                        .requestMatchers(HttpMethod.POST,"/kitchen/items/{id}/advance").hasAnyRole("OWNER","MANAGER","KITCHEN")
                        .anyRequest().denyAll())
                .exceptionHandling(c -> c
                        .authenticationEntryPoint((req, res, ex) -> Errors.write(res, 401, Errors.INVALID, mapper))
                        .accessDeniedHandler((req, res, ex) -> Errors.write(res, 403,
                                new Errors.Problem("FORBIDDEN", "Acesso negado.", null), mapper)))
                .build();
    }

    static class Bearer extends OncePerRequestFilter {
        private final Tokens tokens;
        private final ObjectMapper mapper;

        Bearer(Tokens tokens, ObjectMapper mapper) {
            this.tokens = tokens;
            this.mapper = mapper;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                throws ServletException, IOException {
            String path = req.getRequestURI();
            if (path.startsWith("/store/") || path.startsWith("/orders") || path.startsWith("/kitchen/")) res.setHeader("Cache-Control", "private, no-store");
            if (!path.equals("/auth/login") && !path.equals("/health")) {
                Account account;
                try {
                    account = tokens.authenticate(req.getHeader("Authorization"));
                } catch (RuntimeException ex) {
                    var failure = Errors.serverFailure(ex);
                    Errors.write(res, failure.getStatusCode().value(), failure.getBody(), mapper);
                    return;
                }
                if (account != null) {
                    if (account.mustChangePassword && !List.of("/auth/me", "/auth/logout", "/auth/change-password").contains(path)) {
                        Errors.write(res, 403, new Errors.Problem("PASSWORD_CHANGE_REQUIRED", "Altere sua senha.", null), mapper);
                        return;
                    }
                    if (path.equals("/orders") || path.startsWith("/orders/") || path.startsWith("/kitchen/")) {
                        var error=operationPath(req);
                        if (error!=null) {
                            Errors.write(res,error.code().equals("NOT_FOUND")?404:405,error,mapper);
                            return;
                        }
                    }
                    SecurityContextHolder.getContext().setAuthentication(
                            UsernamePasswordAuthenticationToken.authenticated(account, null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + account.role))));
                }
            }
            chain.doFilter(req, res);
        }
    }
}
