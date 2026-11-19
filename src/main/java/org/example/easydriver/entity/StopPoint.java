package org.example.easydriver.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "stop_points",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_stop_points_trip_order",
                        columnNames = {"trip_id", "stop_order"}
                ),
                @UniqueConstraint(
                        name = "uk_stop_points_trip_city",
                        columnNames = {"trip_id", "city"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StopPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(name = "stop_order", nullable = false)
    private Integer stopOrder;

    @Column(name = "passage_time", nullable = false)
    private LocalDateTime passageTime;

    @Column(
            name = "price_from_departure",
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal priceFromDeparture;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "trip_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_stop_points_trip")
    )
    private Trip trip;
}

