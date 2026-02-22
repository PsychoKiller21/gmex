package com.example.Gmex.Repository;

import com.example.Gmex.Entity.EthBlock;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface EthBlockRepository extends JpaRepository<EthBlock, Long> {
    Optional<EthBlock> findByBlockNumber(Long blockNumber);

    @Query("select b from EthBlock b order by b.blockNumber desc")
    List<EthBlock> findLatest(Pageable pageable);

    @Query("select max(b.blockNumber) from EthBlock b")
    Long findMaxStoredBlockNumber();

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Transactional
    @Query("delete from EthBlock b where b.blockNumber < :minBlockNumberToKeep")
    int deleteBlocksOlderThan(@Param("minBlockNumberToKeep") Long minBlockNumberToKeep);
}
