package ma.rafik.ebank.events;

import ma.rafik.enums.AccountStatus;

public class AccountCreatedEvent {
    private String accountId;
    private double initialBalance;
    private String currency;
    private AccountStatus status;

    public AccountCreatedEvent(String accountId, double initialBalance, String currency, AccountStatus status) {
        this.accountId = accountId;
        this.initialBalance = initialBalance;
        this.currency = currency;
        this.status = status;
    }

    public AccountCreatedEvent() {
    }

    public String getAccountId() {
        return accountId;
    }

    public double getInitialBalance() {
        return initialBalance;
    }

    public String getCurrency() {
        return currency;
    }

    public AccountStatus getStatus() {
        return status;
    }
}
