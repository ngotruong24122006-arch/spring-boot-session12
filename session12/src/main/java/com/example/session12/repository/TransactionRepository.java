package com.example.session12.repository;

import com.example.session12.dto.response.DailyExportResponse;
import com.example.session12.dto.response.TopExportResponse;
import com.example.session12.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction,Long> {

    @Query("""
            SELECT new com.example.medical.dto.response.DailyExportResponse(
                    t.supply.id,
                    t.supply.name,
                    SUM(t.amount)
            )
            FROM Transaction t
            WHERE t.type = com.example.medical.entity.TransactionType.EXPORT
            AND FUNCTION('DATE', t.createdAt) = CURRENT_DATE
            GROUP BY t.supply.id, t.supply.name
            """)
    List<DailyExportResponse> dailyExport();

    @Query("""
            SELECT new com.example.medical.dto.response.TopExportResponse(
                    t.supply.name,
                    SUM(t.amount)
            )
            FROM Transaction t
            WHERE t.type = com.example.medical.entity.TransactionType.EXPORT
            GROUP BY t.supply.name
            ORDER BY SUM(t.amount) DESC
            """)
    List<TopExportResponse> topExport();
}