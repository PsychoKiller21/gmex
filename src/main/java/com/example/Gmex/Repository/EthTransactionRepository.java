package com.example.Gmex.Repository;

import com.example.Gmex.Entity.EthTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EthTransactionRepository extends JpaRepository<EthTransaction, Long> {
    Optional<EthTransaction> findByTxHash(String txHash);
}
