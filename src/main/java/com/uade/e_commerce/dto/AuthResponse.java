package com.uade.e_commerce.dto;

import com.uade.e_commerce.model.Role;
import com.uade.e_commerce.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private Long id;
    private String nombre;
    private String apellido;
    private String nombreUsuario;
    private String email;
    private Role rol;

    public static AuthResponse fromUsuario(Usuario usuario) {
        return new AuthResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getNombreUsuario(),
                usuario.getEmail(),
                usuario.getRole());
    }
}
