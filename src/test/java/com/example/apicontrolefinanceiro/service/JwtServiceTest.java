package com.example.apicontrolefinanceiro.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class JwtServiceTest {

    @Autowired
    JwtService jwtService;

    @Test
    void deveGerarTokenJWT(){

        String token = jwtService.gerarToken("carlos@email.com");
        assertNotNull(token);
    }

    @Test
    void deveValidarTokenJWT(){

        String token = jwtService.gerarToken("carlos@email.com");
        boolean validaToken = jwtService.validarToken(token);

        assertTrue(validaToken);
    }

    @Test
    void deveRejeitarTokenJWTInvalido() {

        String token = "token-invalido";
        boolean validaToken = jwtService.validarToken(token);

        assertFalse(validaToken);
    }

    @Test
    void deveExtrairEmailDoTokenJWT() {

        String token = jwtService.gerarToken("carlos@email.com");
        String extraindoToken = jwtService.extrairEmail(token);

        assertEquals("carlos@email.com", extraindoToken);
    }

    @Test
    void deveRejeitarTokenJWTExpirado() {

        String token = jwtService.gerarToken("carlos@email.com", 0);
        boolean validaToken = jwtService.validarToken(token);

        assertFalse(validaToken);
    }
}
