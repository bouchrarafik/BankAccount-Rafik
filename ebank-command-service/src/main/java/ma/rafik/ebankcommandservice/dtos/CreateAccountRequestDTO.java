package ma.rafik.ebankcommandservice.dtos;

public record CreateAccountRequestDTO(
        double initialBalance, String currency
) {
}
