package com.mesaTech.mesaTech_bff;
import com.mesaTech.mesaTech_bff.client.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.http.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc
class BffEp2Test {
    @Autowired MockMvc mvc;
    @MockitoBean CatalogoClient catalogo;
    @MockitoBean SolicitudClient solicitudes;
    @MockitoBean JwtDecoder decoder;
    @org.junit.jupiter.api.BeforeEach
    void tokenCliente() {
        when(decoder.decode("test")).thenReturn(org.springframework.security.oauth2.jwt.Jwt
            .withTokenValue("test").header("alg", "RS256").subject("cliente")
            .claim("roles", List.of("ROL_CLIENTE")).build());
    }
    @Test void rechazaSinToken() throws Exception {
        mvc.perform(get("/v1/solicitudes/categorias")).andExpect(status().isUnauthorized());
    }
    @Test void permitePreconsultaDelFrontendSinTokenEnAmbasVersiones() throws Exception {
        for (String ruta : List.of("/v1/solicitudes/categorias", "/v2/solicitudes/81")) {
            mvc.perform(options(ruta).header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
        }
        verifyNoInteractions(catalogo, solicitudes);
    }
    @Test void rechazaPreconsultaDeOrigenNoAutorizado() throws Exception {
        mvc.perform(options("/v1/solicitudes/categorias").header("Origin", "https://no-autorizado.invalid")
            .header("Access-Control-Request-Method", "GET"))
            .andExpect(status().isForbidden());
        verifyNoInteractions(catalogo, solicitudes);
    }
    @Test void permiteCategoriasLocalesACliente() throws Exception {
        when(solicitudes.obtenerCategoriasLocales("Bearer test")).thenReturn(List.of());
        mvc.perform(get("/v1/solicitudes/categorias").header("Authorization","Bearer test")
            .with(jwt().authorities(new SimpleGrantedAuthority("ROL_CLIENTE"))))
            .andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(solicitudes).obtenerCategoriasLocales("Bearer test");
    }
    @Test void clienteNoPuedeCrearCategoria() throws Exception {
        mvc.perform(post("/v1/catalogo/categorias").header("Authorization","Bearer test")
            .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Redes\"}")
            .with(jwt().authorities(new SimpleGrantedAuthority("ROL_CLIENTE"))))
            .andExpect(status().isForbidden());
        verifyNoInteractions(catalogo);
    }
    @Test void conservaErrorControladoDelMicroservicio() throws Exception {
        var headers = new HttpHeaders(); headers.setContentType(MediaType.APPLICATION_JSON);
        when(solicitudes.obtenerCategoriasLocales("Bearer test")).thenThrow(
            HttpServerErrorException.create(HttpStatus.SERVICE_UNAVAILABLE, "Unavailable", headers,
                "{\"codigo\":\"PUBLICACION_NO_CONFIRMADA\",\"categoriaId\":12}".getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8));
        mvc.perform(get("/v1/solicitudes/categorias").header("Authorization","Bearer test")
            .with(jwt().authorities(new SimpleGrantedAuthority("ROL_CLIENTE"))))
            .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.categoriaId").value(12));
    }
}
