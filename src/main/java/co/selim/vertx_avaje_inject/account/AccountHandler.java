package co.selim.vertx_avaje_inject.account;

import co.selim.vertx_avaje_inject.web.HttpHandler;
import io.avaje.validation.Validator;
import io.vertx.core.http.HttpHeaders;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import static co.selim.vertx_avaje_inject.web.Request.request;
import static co.selim.vertx_avaje_inject.web.Response.response;

@Singleton
public class AccountHandler implements HttpHandler.ApiHandler {

  private static final Validator validator = Validator.instance();
  private final AccountRepository accountRepository;

  @Inject
  public AccountHandler(AccountRepository accountRepository) {
    this.accountRepository = accountRepository;
  }

  @Override
  public void init(Router router) {
    router.get("/users")
      .handler(this::getAll);

    router.get("/users/:id")
      .handler(this::getById);

    router.post("/users")
      .handler(BodyHandler.create(false))
      .handler(this::save);
  }

  private void getAll(RoutingContext routingContext) {
    response(routingContext)
      .status(200)
      .entity(accountRepository.findAll())
      .send();
  }

  private void getById(RoutingContext routingContext) {
    long id = Long.parseLong(routingContext.pathParam("id"));
    accountRepository.findById(id)
      .ifPresentOrElse(
        p -> response(routingContext).entity(p).send(),
        () -> response(routingContext).status(404).send()
      );
  }

  private void save(RoutingContext routingContext) {
    NewAccount newAccount = request(routingContext)
      .getBodyAsPojo(NewAccount.class);
    validator.validate(newAccount);
    Account account = accountRepository.save(newAccount);
    response(routingContext)
      .header(HttpHeaders.LOCATION, "/users/" + account.id())
      .status(201)
      .entity(account)
      .send();
    routingContext.vertx().eventBus().send("account.created", account.id());
  }
}
