package com.example.Gmex.Entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "eth_tx_log",
        uniqueConstraints = @UniqueConstraint(columnNames = {"txHash", "logIndex"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EthLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String txHash;

    private Long blockNumber;

    private Integer logIndex;

    private String address;

    @Column(columnDefinition = "TEXT")
    private String topicsJson;

    @Column(columnDefinition = "TEXT")
    private String data;

    private Boolean removed;
}
