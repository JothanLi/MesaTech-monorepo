package com.mesaTech.mesaTech_bff;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class MesaTechBffApplicationTests {

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    com.mesaTech.mesaTech_bff.client.CatalogoClient catalogoClient;
    @org.springframework.test.context.bean.override.mockito.MockitoBean
    com.mesaTech.mesaTech_bff.client.SolicitudClient solicitudClient;
    @org.springframework.test.context.bean.override.mockito.MockitoBean
    org.springframework.security.oauth2.jwt.JwtDecoder jwtDecoder;

	@Test
	void contextLoads() {
	}

}
