package ma.rafik.ebank.events;

public class AccountCreditedEvent {
    private String accountId;
    private double amount;
    private String currency;

    public AccountCreditedEvent() {
    }

    public AccountCreditedEvent(String accountId, double amount, String currency) {
        this.accountId = accountId;
        this.amount = amount;
        this.currency = currency;
    }

    public String getAccountId() {
        return accountId;
    }

    public double getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }
}
