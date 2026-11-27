package cl.hikeshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import cl.hikeshop.repository.ProductoRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

// Pruebas de punta a punta de la API: HTTP -> seguridad -> servicio -> base de datos (H2)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiIntegracionTest {

    private static final String PRODUCTO_NUEVO = """
            {"codigo":"TEST01","nombre":"Bastón de prueba","categoriaId":4,"tipo":"Bastón",
             "descripcion":"","precio":10000,"stock":5,"stockCritico":1,"imagen":""}""";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private ProductoRepository productos;

    private JsonNode login(String correo, String clave) throws Exception {
        String respuesta = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"clave\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta);
    }

    private String token(String correo, String clave) throws Exception {
        return "Bearer " + login(correo, clave).get("accessToken").asText();
    }

    private MockHttpServletRequestBuilder conJson(MockHttpServletRequestBuilder peticion, String cuerpo) {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
    }

    @Test
    void loginEntregaTokensYNoExponeLaClave() throws Exception {
        JsonNode sesion = login("pipemallada@duoc.cl", "Hike2026");
        assertThat(sesion.get("accessToken").asText()).isNotBlank();
        assertThat(sesion.get("refreshToken").asText()).isNotBlank();
        assertThat(sesion.get("usuario").get("rol").asText()).isEqualTo("ADMINISTRADOR");
        assertThat(sesion.get("usuario").has("clave")).isFalse();
    }

    @Test
    void loginConClaveIncorrectaResponde401() throws Exception {
        mvc.perform(conJson(post("/api/v1/auth/login"), "{\"correo\":\"pipemallada@duoc.cl\",\"clave\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void registroCreaSiempreUnClienteAunqueSePidaOtroRol() throws Exception {
        String cuerpo = """
                {"run":"98765432K","nombre":"Ana","apellidos":"Pérez","correo":"ana@gmail.com","clave":"ana123",
                 "rol":"ADMINISTRADOR","region":"Región Metropolitana","comuna":"Santiago","direccion":"Calle 1"}""";
        // 98765432K no cumple el modulo 11 -> 400
        mvc.perform(conJson(post("/api/v1/auth/registro"), cuerpo)).andExpect(status().isBadRequest());

        mvc.perform(conJson(post("/api/v1/auth/registro"), cuerpo.replace("98765432K", "987654325")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CLIENTE"));
        token("ana@gmail.com", "ana123");
    }

    @Test
    void productosSonPublicosParaLeer() throws Exception {
        mvc.perform(get("/api/v1/productos")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(30));
        mvc.perform(get("/api/v1/productos/1")).andExpect(status().isOk()).andExpect(jsonPath("$.categoria.nombre").value("Calzado"));
        mvc.perform(get("/api/v1/productos/9999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/categorias")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void sinTokenNoSePuedeCrearProducto() throws Exception {
        mvc.perform(conJson(post("/api/v1/productos"), PRODUCTO_NUEVO)).andExpect(status().isUnauthorized());
    }

    @Test
    void clienteYVendedorRecibenProhibidoEnAccionesDeAdministrador() throws Exception {
        String cliente = token("cliente@gmail.com", "Cliente26");
        String vendedor = token("vendedor@duoc.cl", "Vende2026");

        mvc.perform(conJson(post("/api/v1/productos"), PRODUCTO_NUEVO).header("Authorization", cliente)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/usuarios").header("Authorization", cliente)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/boletas").header("Authorization", cliente)).andExpect(status().isForbidden());

        mvc.perform(delete("/api/v1/productos/1").header("Authorization", vendedor)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/usuarios").header("Authorization", vendedor)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/boletas").header("Authorization", vendedor)).andExpect(status().isOk());
    }

    @Test
    void administradorHaceElCrudCompletoDeProductos() throws Exception {
        String admin = token("pipemallada@duoc.cl", "Hike2026");

        String creado = mvc.perform(conJson(post("/api/v1/productos"), PRODUCTO_NUEVO).header("Authorization", admin))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoria.nombre").value("Equipamiento"))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(creado).get("id").asLong();

        mvc.perform(conJson(post("/api/v1/productos"), PRODUCTO_NUEVO).header("Authorization", admin))
                .andExpect(status().isConflict());

        mvc.perform(conJson(put("/api/v1/productos/" + id), PRODUCTO_NUEVO.replace("10000", "12990")).header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(12990));

        mvc.perform(delete("/api/v1/productos/" + id).header("Authorization", admin)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/productos/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void productoInvalidoResponde400ConMensaje() throws Exception {
        String admin = token("pipemallada@duoc.cl", "Hike2026");
        mvc.perform(conJson(post("/api/v1/productos"), PRODUCTO_NUEVO.replace("10000", "-5")).header("Authorization", admin))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El precio no puede ser negativo."));
    }

    @Test
    void administradorCambiaRolYEstadoDeUnUsuario() throws Exception {
        String admin = token("pipemallada@duoc.cl", "Hike2026");
        String cuerpo = """
                {"run":"111111111","nombre":"Victor","apellidos":"Soto Vera","correo":"vendedor@duoc.cl","clave":"",
                 "rol":"CLIENTE","activo":false,"region":"Región Metropolitana","comuna":"Providencia","direccion":"Av. 1"}""";
        String lista = mvc.perform(get("/api/v1/usuarios").header("Authorization", admin))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long idVendedor = 0;
        for (JsonNode usuario : json.readTree(lista)) {
            if (usuario.get("correo").asText().equals("vendedor@duoc.cl")) idVendedor = usuario.get("id").asLong();
        }

        mvc.perform(conJson(put("/api/v1/usuarios/" + idVendedor), cuerpo.replace("\"clave\":\"\",", "")).header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.activo").value(false));

        // Un usuario desactivado ya no puede entrar
        mvc.perform(conJson(post("/api/v1/auth/login"), "{\"correo\":\"vendedor@duoc.cl\",\"clave\":\"Vende2026\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void compraDescuentaStockYAplicaCuponEnElServidor() throws Exception {
        String cliente = token("cliente@gmail.com", "Cliente26");
        int stockAntes = productos.findById(1L).orElseThrow().getStock();

        mvc.perform(conJson(post("/api/v1/boletas"), "{\"items\":[{\"productoId\":1,\"cantidad\":2}],\"cupon\":\"blackfriday\"}")
                        .header("Authorization", cliente))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(319980))
                .andExpect(jsonPath("$.descuento").value(159990))
                .andExpect(jsonPath("$.total").value(159990))
                .andExpect(jsonPath("$.detalles[0].precioUnitario").value(159990));

        assertThat(productos.findById(1L).orElseThrow().getStock()).isEqualTo(stockAntes - 2);

        mvc.perform(conJson(post("/api/v1/boletas"), "{\"items\":[{\"productoId\":1,\"cantidad\":999}]}")
                        .header("Authorization", cliente))
                .andExpect(status().isConflict());
    }

    @Test
    void cuponInexistenteResponde404() throws Exception {
        mvc.perform(get("/api/v1/cupones/XMAS2026")).andExpect(status().isOk()).andExpect(jsonPath("$.descuento").value(44));
        mvc.perform(get("/api/v1/cupones/NOEXISTE")).andExpect(status().isNotFound());
    }

    @Test
    void refreshTokenRenuevaLaSesionPeroNoSirveComoAccessToken() throws Exception {
        String refresh = login("pipemallada@duoc.cl", "Hike2026").get("refreshToken").asText();

        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + refresh)).andExpect(status().isUnauthorized());

        mvc.perform(conJson(post("/api/v1/auth/refresh"), "{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());

        mvc.perform(conJson(post("/api/v1/auth/refresh"), "{\"refreshToken\":\"token-falso\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void swaggerEstaDisponible() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.info.title").value("HikeShop API"));
    }
}
