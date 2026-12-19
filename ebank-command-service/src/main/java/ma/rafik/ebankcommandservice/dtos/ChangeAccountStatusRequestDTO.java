package ma.rafik.ebankcommandservice.dtos;


import ma.rafik.enums.AccountStatus;

public record ChangeAccountStatusRequestDTO(
        String accountId,
        AccountStatus status
) {
}
