package com.example.apicontrolefinanceiro.service;

import com.example.apicontrolefinanceiro.model.Usuario;
import com.example.apicontrolefinanceiro.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


@ExtendWith(MockitoExtension.class)
public class UsuarioDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private UsuarioDetailsService usuarioDetailsService;

    @BeforeEach
    void configurar() {
        usuarioDetailsService = new UsuarioDetailsService(usuarioRepository);
    }

    @Test
    void deveBuscarUsuarioPeloEmail() {

        Usuario usuario = new Usuario();
        usuario.setNome("Carlos");
        usuario.setEmail("carlos@email.com");
        usuario.setSenha("Senha123");

        when(usuarioRepository.findByEmail("carlos@email.com"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado = usuarioDetailsService.loadUserByUsername("carlos@email.com");

        assertEquals("carlos@email.com", resultado.getUsername());
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoEncontrado() {

        when(usuarioRepository.findByEmail("naoexiste@email.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> usuarioDetailsService.loadUserByUsername("naoexiste@email.com")
        );
    }

    @Test
    void deveRetornarUsuarioComAutoridade(){

        Usuario usuario = new Usuario();
        usuario.setNome("Carlos");
        usuario.setEmail("carlos@email.com");
        usuario.setSenha("Senha123");

        when(usuarioRepository.findByEmail("carlos@email.com"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado = usuarioDetailsService.loadUserByUsername("carlos@email.com");

        assertTrue(resultado.getAuthorities()
                .stream()
                .anyMatch(autoridade -> autoridade.getAuthority().equals("ROLE_USER")));

    }

    @Test
    void deveRetornarSenhaDoUsuario() {

        Usuario usuario = new Usuario();
        usuario.setNome("Carlos");
        usuario.setEmail("carlos@email.com");
        usuario.setSenha("Senha123");

        when(usuarioRepository.findByEmail("carlos@email.com"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado = usuarioDetailsService.loadUserByUsername("carlos@email.com");

        assertEquals("Senha123", resultado.getPassword());
    }
}