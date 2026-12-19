package ma.rafik.ebankqueryservice.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.rafik.ebank.events.AccountCreatedEvent;
import ma.rafik.ebank.events.AccountCreditedEvent;
import ma.rafik.ebank.events.AccountDebitedEvent;
import ma.rafik.ebank.events.AccountStatusChangedEvent;
import ma.rafik.ebankqueryservice.entities.AccountTransaction;
import ma.rafik.ebankqueryservice.entities.BankAccount;
import ma.rafik.ebankqueryservice.entities.TransactionType;
import ma.rafik.ebankqueryservice.queries.GetAllAccounts;
import ma.rafik.ebankqueryservice.repository.AccountRepository;
import ma.rafik.ebankqueryservice.repository.TransactionRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@Slf4j
public class AccountServiceEventHandler {
    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;

    public AccountServiceEventHandler(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }
    @EventHandler
    public void on(AccountCreatedEvent event, EventMessage eventMessage){
        log.info("=========== AccountCreatedEvent Received =========");
        BankAccount bankAccount =
                 BankAccount.builder()
                         .accountId(event.getAccountId())
                         .balance(event.getInitialBalance())
                         .createdAt(eventMessage.getTimestamp())
                         .status(event.getStatus())
                         .currency(event.getCurrency())
                         .build();
         accountRepository.save(bankAccount);
    }
    @EventHandler
    public void on(AccountCreditedEvent event, EventMessage eventMessage){
        log.info("=========== AccountCreditedEvent Received =========");
        BankAccount bankAccount = accountRepository.findById(event.getAccountId())
                        .get();
        bankAccount.setBalance(bankAccount.getBalance()+event.getAmount());
        BankAccount savedAccount = accountRepository.save(bankAccount);
        AccountTransaction accountTransaction=
                AccountTransaction.builder()
                        .id(eventMessage.getIdentifier())
                        .amount(event.getAmount())
                        .type(TransactionType.CREDIT)
                        .bankAccount(savedAccount)
                        .timestamp(eventMessage.getTimestamp())
                        .build();
        transactionRepository.save(accountTransaction);
    }

    @EventHandler
    public void on(AccountDebitedEvent event, EventMessage eventMessage){
        log.info("=========== AccountDebitedEvent Received =========");
        BankAccount bankAccount = accountRepository.findById(event.getAccountId())
                .get();
        bankAccount.setBalance(bankAccount.getBalance()-event.getAmount());
        BankAccount savedAccount = accountRepository.save(bankAccount);
        AccountTransaction accountTransaction=
                AccountTransaction.builder()
                        .id(eventMessage.getIdentifier())
                        .amount(event.getAmount())
                        .type(TransactionType.DEBIT)
                        .bankAccount(savedAccount)
                        .timestamp(eventMessage.getTimestamp())
                        .build();
        transactionRepository.save(accountTransaction);
    }
    @EventHandler
    public void on(AccountStatusChangedEvent event, EventMessage eventMessage){
        log.info("=========== AccountStatusChangedEvent Received =========");
        BankAccount bankAccount = accountRepository.findById(event.getAccountId())
                .get();
        bankAccount.setStatus(event.getNewStatus());
        accountRepository.save(bankAccount);
    }
    @QueryHandler
    public List<BankAccount> on(GetAllAccounts query){
        return accountRepository.findAll();
    }
}
