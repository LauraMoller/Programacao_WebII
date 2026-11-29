package com.petshop.Security;

import com.petshop.DAO.UsuarioDAO;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioDAO usuarioDAO;

    public JwtFilter(JwtService jwtService, UsuarioDAO usuarioDAO) {
        this.jwtService = jwtService;
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String cabecalho = request.getHeader("Authorization");

        if (cabecalho != null && cabecalho.startsWith("Bearer ")) {
            try {
                String login = jwtService.extrairLogin(cabecalho.substring(7));
                usuarioDAO.buscarPorLogin(login).ifPresent(usuario -> {
                    var papel = new SimpleGrantedAuthority("ROLE_" + usuario.getPapel());
                    var autenticacao = new UsernamePasswordAuthenticationToken(login, null, List.of(papel));
                    SecurityContextHolder.getContext().setAuthentication(autenticacao);
                });
            } catch (Exception e) {
            }
        }
        chain.doFilter(request, response);
    }
}
