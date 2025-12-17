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
@Table(name = "aspirante")
public class Aspirante extends Usuario {

    @Column(length = 255)
    private String habilidades;
}
