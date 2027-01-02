package com.example.apicontrolefinanceiro.config;

import com.example.apicontrolefinanceiro.service.JwtService;
import com.example.apicontrolefinanceiro.service.UsuarioDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UsuarioDetailsService usuarioDetailsService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void configurar() {
        jwtAuthenticationFilter = new JwtAuthenticationFilter(
                jwtService,
                usuarioDetailsService
        );

        SecurityContextHolder.clearContext();
    }

    @Test
    void deveContinuarRequisicaoSemToken() throws Exception {

        when(request.getHeader("Authorization")).thenReturn(null);

        jwtAuthenticationFilter.doFilterInternal(
                request,
                response,
                filterChain
        );

        verify(filterChain).doFilter(request, response);

        verifyNoInteractions(jwtService, usuarioDetailsService);
    }

    @Test
    void deveContinuarRequisicaoComTokenInvalido() throws Exception {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer token-invalido");

        when(jwtService.validarToken("token-invalido"))
                .thenReturn(false);

        jwtAuthenticationFilter.doFilterInternal(
                request,
                response,
                filterChain
        );

        verify(jwtService, never()).extrairEmail("token-invalido");

        verifyNoInteractions( usuarioDetailsService);
    }

    @Test
    void deveAutenticarUsuarioComTokenValido() throws Exception {

        String token = "token-valido";

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.validarToken(token))
                .thenReturn(true);

        when(jwtService.extrairEmail(token))
                .thenReturn("carlos@email.com");

        UserDetails usuario = User.withUsername("carlos@email.com")
                .password("Senha123")
                .authorities("ROLE_USER")
                .build();

        when(usuarioDetailsService.loadUserByUsername("carlos@email.com"))
                .thenReturn(usuario);

        jwtAuthenticationFilter.doFilterInternal(
                request,
                response,
                filterChain
        );

        verify(usuarioDetailsService).loadUserByUsername("carlos@email.com");

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void deveIgnorarRequisicoesDoSwagger() {

        when(request.getServletPath()).thenReturn("/swagger-ui/index.html");

        boolean resultado = jwtAuthenticationFilter.shouldNotFilter(request);

        assertTrue(resultado);
    }

    @Test
    void naoDeveSubstituirAutenticacaoExistente() throws Exception {

        UsernamePasswordAuthenticationToken autenticacao =
                new UsernamePasswordAuthenticationToken(
                        "usuario-existente",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );

        SecurityContextHolder.getContext().setAuthentication(autenticacao);

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer token-invalido");

        when(jwtService.validarToken("token-invalido"))
                .thenReturn(true);

        jwtAuthenticationFilter.doFilterInternal(
                request,
                response,
                filterChain
        );

        verifyNoInteractions( usuarioDetailsService);

        assertSame(
                autenticacao,
                SecurityContextHolder.getContext().getAuthentication()
        );
    }

    @Test
    void deveIgnorarCabecalhoSemBearer() throws Exception {

        when(request.getHeader("Authorization"))
                .thenReturn("Basic token-123");

        jwtAuthenticationFilter.doFilterInternal(
                request,
                response,
                filterChain
        );

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, usuarioDetailsService);
    }

    @Test
    void deveIgnorarRequisicoesDaApiDocs() {

        when(request.getServletPath()).thenReturn("/v3/api-docs/");

        boolean resultado = jwtAuthenticationFilter.shouldNotFilter(request);

        assertTrue(resultado);
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoEncontrado() throws Exception{

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer token-valido");

        when(jwtService.validarToken("token-valido"))
                .thenReturn(true);

        when(jwtService.extrairEmail("token-valido"))
                .thenReturn("inexistente@email.com");

        when(usuarioDetailsService.loadUserByUsername("inexistente@email.com"))
                .thenThrow(new UsernameNotFoundException("Usuário não encontrado"));

        assertThrows(
                UsernameNotFoundException.class,
                () -> jwtAuthenticationFilter.doFilterInternal(request, response, filterChain)
        );

    }
}
