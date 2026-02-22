package com.example.Gmex.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "eth_block",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_eth_block_number", columnNames = {"block_number"}),
                @UniqueConstraint(name = "uk_eth_block_hash", columnNames = {"block_hash"})
        },
        indexes = {
                @Index(name = "idx_eth_block_number_desc", columnList = "block_number"),
                @Index(name = "idx_eth_block_hash", columnList = "block_hash")
        }
)
public class EthBlock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="block_number", nullable = false)
    private Long blockNumber;

    @Column(name="block_hash", nullable = false, length = 66)
    private String blockHash;

    @Column(name="parent_hash", nullable = false, length = 66)
    private String parentHash;

    @Column(name="timestamp", nullable = false)
    private Instant timestamp;

    @OneToMany(mappedBy = "block", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<EthTransaction> transactions = new ArrayList<>();
}
