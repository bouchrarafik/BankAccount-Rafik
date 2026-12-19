package ma.rafik.ebankcommandservice.aggregates;

import lombok.extern.slf4j.Slf4j;
import ma.rafik.ebank.events.AccountCreatedEvent;
import ma.rafik.ebank.events.AccountCreditedEvent;
import ma.rafik.ebank.events.AccountDebitedEvent;
import ma.rafik.ebank.events.AccountStatusChangedEvent;
import ma.rafik.ebankcommandservice.commands.ChangeAccountStatusCommand;
import ma.rafik.ebankcommandservice.commands.CreateAccountCommand;
import ma.rafik.ebankcommandservice.commands.CreditAccountCommand;
import ma.rafik.ebankcommandservice.commands.DebitAccountCommand;

import ma.rafik.enums.AccountStatus;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@Slf4j
public class


AccountAggregate {
    @AggregateIdentifier
    private String accountId;
    private double balance;
    private String currency;
    private AccountStatus status;
    // Pour Axon Framework
    public AccountAggregate(){}

    @CommandHandler
    // Fonction de décision
    public AccountAggregate(CreateAccountCommand command){
        log.info("******** CreateAccountCommand Received ******** ");
        if (command.getInitialBalance()<=0) throw
          new RuntimeException("Initial balance should positive");
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.getAccountId(),
                command.getInitialBalance(),
                command.getCurrency(),
                AccountStatus.CREATED
        ));
    }

    @CommandHandler
    public void handle(CreditAccountCommand command){
        log.info("******** CreditAccountCommand Received ******** ");
        if (command.getAmount()<=0) throw
                new RuntimeException("Initial balance should positive");
        if (!this.status.equals(AccountStatus.ACTIVATED))
            throw new RuntimeException("Account not activated");
        AggregateLifecycle.apply(new AccountCreditedEvent(
                command.getAccountId(),
                command.getAmount(),
                command.getCurrency()
        ));
    }

    @CommandHandler
    public void handle(DebitAccountCommand command){
        log.info("******** CreditAccountCommand Received ******** ");
        if (command.getAmount()<=0) throw
                new RuntimeException("Initial balance should positive");
        if (!this.status.equals(AccountStatus.ACTIVATED))
            throw new RuntimeException("Account not activated");

        if (this.balance < command.getAmount())
        throw new RuntimeException("Balance not sufficient");
        AggregateLifecycle.apply(new AccountDebitedEvent(
                command.getAccountId(),
                command.getAmount(),
                command.getCurrency()
        ));
    }
    @CommandHandler
    public void handle(ChangeAccountStatusCommand command){
        log.info("******** ChangeAccountStatusCommand Received ******** ");
        if (this.status.equals(command.getStatus()))
            throw new RuntimeException("Account is already in this state : "
                    + command.getStatus());
        AggregateLifecycle.apply(new AccountStatusChangedEvent(
                command.getAccountId(),
                command.getStatus()
        ));
    }


    @EventSourcingHandler
    public void on(AccountCreatedEvent event){
        log.info("========= AccountCreatedEvent Occured ======= ");
       this.accountId = event.getAccountId();
       this.balance = event.getInitialBalance();
       this.currency = event.getCurrency();
       this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event){
        log.info("========= AccountCreditedEvent Occured ======= ");
        this.accountId = event.getAccountId();
        this.balance = this.balance + event.getAmount();
    }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event){
        log.info("========= AccountDebitedEvent Occured ======= ");
        this.accountId = event.getAccountId();
        this.balance = this.balance - event.getAmount();
    }
    @EventSourcingHandler
    public void on(AccountStatusChangedEvent event){
        log.info("========= AccountStatusChangedEvent Occured ======= ");
        this.accountId = event.getAccountId();
        this.status = event.getNewStatus();
    }

}
