package com.example.Gmex.Repository;

import com.example.Gmex.Entity.EthLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

public interface EthLogRepository extends JpaRepository<EthLog, Long> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Transactional
    @Query("delete from EthLog l where l.txHash in :txHashes")
    void deleteByTxHashIn(Collection<String> txHashes);

    List<EthLog> findByAddressIgnoreCase(String address);

    long countByTxHash(String txHash);
}
