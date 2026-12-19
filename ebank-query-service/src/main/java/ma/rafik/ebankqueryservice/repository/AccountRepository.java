package ma.rafik.ebankqueryservice.repository;

import ma.rafik.ebankqueryservice.entities.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository
        extends JpaRepository<BankAccount, String> {
}
