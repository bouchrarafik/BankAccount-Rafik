package ma.rafik.ebankcommandservice.dtos;

public record CreditAccountRequestDTO(
        String accountId,
        double amount,
        String currency
) {
}
