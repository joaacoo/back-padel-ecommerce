package com.uade.e_commerce;

import com.uade.e_commerce.model.Producto;
import com.uade.e_commerce.model.Role;
import com.uade.e_commerce.model.Usuario;
import com.uade.e_commerce.repository.ProductoRepository;
import com.uade.e_commerce.repository.UsuarioRepository;
import com.uade.e_commerce.security.JwtAuthenticationFilter;
import com.uade.e_commerce.security.JwtService;
import jakarta.servlet.http.Cookie;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class AdministracionProductosTests {
    @Autowired WebApplicationContext context;
    @Autowired FilterChainProxy securityFilter;
    @Autowired JwtService jwtService;
    @Autowired UsuarioRepository usuarios;
    @Autowired ProductoRepository productos;

    private MockMvc mvc;
    private Usuario administrador;
    private Usuario otroAdministrador;

    private static final String DATOS = """
            {"nombre":"Paleta nueva","precio":125000,"stock":5,"categoria":"Paletas"}
            """;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityFilter).build();
        administrador = usuario("admin-productos", Role.ADMIN);
        otroAdministrador = usuario("otro-admin-productos", Role.ADMIN);
    }

    @Test
    void listadoPropioRequiereSesionYRolAdmin() throws Exception {
        mvc.perform(get("/api/productos/mis-productos")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/productos/mis-productos").cookie(cookie(usuario("comprador", Role.USER))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/productos/mis-productos").cookie(cookie(administrador)))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void listaSoloProductosPropiosOrdenadosYConservaCatalogoPublico() throws Exception {
        producto("Zeta", administrador);
        producto("Alfa", administrador);
        producto("Otro", otroAdministrador);
        producto("Anterior sin dueño", null);

        mvc.perform(get("/api/productos/mis-productos").cookie(cookie(administrador)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Alfa"))
                .andExpect(jsonPath("$[1].nombre").value("Zeta"))
                .andExpect(jsonPath("$[0].administrador").doesNotExist());
        mvc.perform(get("/api/productos"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void publicarAsignaAlAdministradorDeLaCookie() throws Exception {
        mvc.perform(post("/api/productos").cookie(cookie(administrador))
                        .contentType(MediaType.APPLICATION_JSON).content(DATOS))
                .andExpect(status().isCreated());
        var propios = productos.findByAdministradorIdOrderByNombreAsc(administrador.getId());
        assertThat(propios).hasSize(1);
        assertThat(propios.get(0).getNombre()).isEqualTo("Paleta nueva");
        assertThat(productos.findByAdministradorIdOrderByNombreAsc(otroAdministrador.getId())).isEmpty();
    }

    @Test
    void soloElDuenoPuedeEditarYEliminar() throws Exception {
        Producto producto = producto("Original", administrador);
        String ruta = "/api/productos/" + producto.getId();
        mvc.perform(put(ruta).cookie(cookie(otroAdministrador))
                        .contentType(MediaType.APPLICATION_JSON).content(DATOS))
                .andExpect(status().isNotFound());
        mvc.perform(delete(ruta).cookie(cookie(otroAdministrador)))
                .andExpect(status().isNotFound());
        assertThat(productos.findById(producto.getId()).orElseThrow().getNombre()).isEqualTo("Original");

        mvc.perform(put(ruta).cookie(cookie(administrador))
                        .contentType(MediaType.APPLICATION_JSON).content(DATOS))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(5));
        assertThat(productos.findById(producto.getId()).orElseThrow().getAdministrador().getId())
                .isEqualTo(administrador.getId());
        mvc.perform(delete(ruta).cookie(cookie(administrador)))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
        assertThat(productos.existsById(producto.getId())).isFalse();
        mvc.perform(delete(ruta).cookie(cookie(administrador))).andExpect(status().isNotFound());
    }

    @Test
    void noPermiteModificarProductosSinDuenoNiEliminarSinPermisos() throws Exception {
        Producto producto = producto("Anterior", null);
        String ruta = "/api/productos/" + producto.getId();
        mvc.perform(delete(ruta)).andExpect(status().isUnauthorized());
        mvc.perform(delete(ruta).cookie(cookie(usuario("cliente", Role.USER))))
                .andExpect(status().isForbidden());
        mvc.perform(delete(ruta).cookie(cookie(administrador))).andExpect(status().isNotFound());
        mvc.perform(put(ruta).cookie(cookie(administrador))
                        .contentType(MediaType.APPLICATION_JSON).content(DATOS))
                .andExpect(status().isNotFound());
        assertThat(productos.existsById(producto.getId())).isTrue();
    }

    private Usuario usuario(String nombre, Role rol) {
        return usuarios.save(new Usuario(nombre, "Test", nombre, nombre + "@test.com", "password", null, null, rol));
    }

    private Cookie cookie(Usuario usuario) {
        return new Cookie(JwtAuthenticationFilter.JWT_COOKIE_NAME, jwtService.generateToken(usuario));
    }

    private Producto producto(String nombre, Usuario propietario) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setPrecio(new BigDecimal("1000"));
        producto.setStock(2);
        producto.setCategoria("Paletas");
        producto.setAdministrador(propietario);
        return productos.save(producto);
    }
}
