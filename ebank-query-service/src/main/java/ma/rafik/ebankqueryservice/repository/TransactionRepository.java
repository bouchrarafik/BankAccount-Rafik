package ma.rafik.ebankqueryservice.repository;

import ma.rafik.ebankqueryservice.entities.AccountTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<AccountTransaction, String> {
}
