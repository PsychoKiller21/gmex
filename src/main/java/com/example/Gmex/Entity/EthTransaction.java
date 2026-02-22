package com.example.Gmex.Entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "eth_transaction",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_eth_tx_hash", columnNames = {"tx_hash"})
        },
        indexes = {
                @Index(name = "idx_eth_tx_block_number", columnList = "block_number"),
                @Index(name = "idx_eth_tx_hash", columnList = "tx_hash")
        }
)
public class EthTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="tx_hash", nullable = false, length = 66)
    private String txHash;

    @Column(name="block_number", nullable = false)
    private Long blockNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="block_id", nullable = false, foreignKey = @ForeignKey(name = "fk_tx_block"))
    private EthBlock block;
}
