package ma.rafik.ebank.events;


import ma.rafik.enums.AccountStatus;

public class AccountStatusChangedEvent {
    private String accountId;
    private AccountStatus newStatus;

    public AccountStatusChangedEvent() {
    }

    public AccountStatusChangedEvent(String accountId, AccountStatus newStatus) {
        this.accountId = accountId;
        this.newStatus = newStatus;
    }

    public String getAccountId() {
        return accountId;
    }

    public AccountStatus getNewStatus() {
        return newStatus;
    }
}
