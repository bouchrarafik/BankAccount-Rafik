package ma.rafik.ebankqueryservice.controllers;

import ma.rafik.ebankqueryservice.entities.BankAccount;
import ma.rafik.ebankqueryservice.queries.GetAllAccounts;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.modelling.saga.ResourceInjector;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/accounts")
public class AccountQueryController {
    private final ResourceInjector resourceInjector;
    private QueryGateway queryGateway;

    public AccountQueryController(QueryGateway queryGateway, ResourceInjector resourceInjector) {
        this.queryGateway = queryGateway;
        this.resourceInjector = resourceInjector;
    }
    @GetMapping("/all")
    public CompletableFuture<List<BankAccount>> allAccounts(){
        CompletableFuture<List<BankAccount>> response =
                queryGateway.query(new GetAllAccounts(),
                ResponseTypes.multipleInstancesOf(BankAccount.class));
        return response;
    }
}
