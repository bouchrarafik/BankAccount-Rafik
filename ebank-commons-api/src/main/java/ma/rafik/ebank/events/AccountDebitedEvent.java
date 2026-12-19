package ma.rafik.ebank.events;

public class AccountDebitedEvent {
    private String accountId;
    private double amount;
    private String currency;

    public AccountDebitedEvent() {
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

    public AccountDebitedEvent(String accountId, double amount, String currency) {
        this.accountId = accountId;
        this.amount = amount;
        this.currency = currency;
    }
}
