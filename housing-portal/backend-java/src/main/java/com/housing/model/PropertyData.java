package com.housing.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "properties")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertyData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "crim")
    private double crim;

    @Column(name = "zn")
    private double zn;

    @Column(name = "indus")
    private double indus;

    @Column(name = "chas")
    private double chas;

    @Column(name = "nox")
    private double nox;

    @Column(name = "rm")
    private double rm;

    @Column(name = "age")
    private double age;

    @Column(name = "dis")
    private double dis;

    @Column(name = "rad")
    private double rad;

    @Column(name = "tax")
    private double tax;

    @Column(name = "ptratio")
    private double ptRatio;

    @Column(name = "b")
    private double b;

    @Column(name = "lstat")
    private double lstat;

    @Column(name = "price")
    private double price;

    @Column(name = "location")
    private String location;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;
}