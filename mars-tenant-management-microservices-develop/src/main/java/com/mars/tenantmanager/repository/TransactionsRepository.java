package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.TransactionsEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TransactionsRepository
		extends JpaRepository<TransactionsEntity, Long>, JpaSpecificationExecutor<TransactionsEntity> {

	@Query("select t from TransactionsEntity t where t.corelationId=?1 and t.transactionType like ?2")
	Optional<TransactionsEntity> getTransactionDetails(String correlationId, String type);

	@Query("select t from TransactionsEntity t where t.corelationId=?1")
	Optional<TransactionsEntity> getTransactionDetailById(String correlationId);

	@Query(value = "SELECT * FROM TRANSACTIONS t WHERE t.TRANSACTION_TYPE=?1 AND t.PROJECT_ID=?2 order by TRANSACTION_ID desc", nativeQuery = true)
	List<TransactionsEntity> getDescendingTransactions(String transactionType, Long projectId, Pageable pageable);

	@Query(value = "SELECT * FROM TRANSACTIONS t WHERE t.TRANSACTION_TYPE=?1 AND t.MODULE_NAME=?2 AND t.PROJECT_ID=?3 order by TRANSACTION_ID desc", nativeQuery = true)
	List<TransactionsEntity> getDescendingTransactionsByModule(String transactionType, String module, Long projectId,
			Pageable pageable);

	@Query(value = "SELECT * FROM TRANSACTIONS t WHERE t.TRANSACTION_TYPE=?1 AND t.PROJECT_ID=?2", nativeQuery = true)
	List<TransactionsEntity> getAllTransactions(String transactionType, Long projectId);

	@Query(value = "SELECT * FROM TRANSACTIONS t WHERE t.TRANSACTION_TYPE=?1 AND t.MODULE_NAME=?2 AND t.PROJECT_ID=?3", nativeQuery = true)
	List<TransactionsEntity> getAllTransactionsByModule(String transactionType, String module, Long projectId);

}
