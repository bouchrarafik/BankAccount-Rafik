package ma.rafik.ebankcommandservice.dtos;

public record DebitAccountRequestDTO(
        String accountId,
        double amount,
        String currency
) {
}
