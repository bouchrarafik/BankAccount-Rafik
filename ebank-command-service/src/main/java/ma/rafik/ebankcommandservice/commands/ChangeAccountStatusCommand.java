package ma.rafik.ebankcommandservice.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.rafik.enums.AccountStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @AllArgsConstructor
public class ChangeAccountStatusCommand {
    @TargetAggregateIdentifier
    private String accountId;
    private AccountStatus status;
}
