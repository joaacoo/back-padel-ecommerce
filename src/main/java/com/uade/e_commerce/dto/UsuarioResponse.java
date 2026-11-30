package com.uade.e_commerce.dto;

import java.time.LocalDate;
import com.uade.e_commerce.model.Role;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponse {
    private Long id;
    private String nombre;
    private String email;
    private String sexo;
    private LocalDate fechaNacimiento;
    private Role rol;
}
