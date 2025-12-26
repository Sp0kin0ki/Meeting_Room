package com.example.myProject.entity;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "static_values")
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class StaticValues {
    @Id
    private String key;

    @Column(unique = false, nullable = false)
    private String value;
}