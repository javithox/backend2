package org.example.dtos;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class EmpleadoDTO {

    private Long idEmpleado;
    private String runEmpleado;
    private String nombreEmpleado;
    private String correoEmpleado;
}
