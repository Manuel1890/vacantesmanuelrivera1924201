package com.manuel_rivera.vacantes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "empleador")
public class Empleador extends Usuario {

    @Column(length = 150)
    private String empresa;
}
