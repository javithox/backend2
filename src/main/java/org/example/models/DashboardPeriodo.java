package org.example.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "dashboard_periodo")
@Getter
@Setter
@NoArgsConstructor
public class DashboardPeriodo {
    @Id
    private Long id = 1L;

    @Column(nullable = false)
    private LocalDateTime inicioPeriodo;
}
