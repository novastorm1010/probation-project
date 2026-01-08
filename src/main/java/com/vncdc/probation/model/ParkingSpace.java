package com.vncdc.probation.model;

import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "parking_spaces")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSpace {

    @Id
    private Integer id;

    private String description;
}