package co.selim.vertx_avaje_inject.account;

import jakarta.inject.Singleton;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Singleton
public class AccountRepository {

  private final AtomicLong NEXT_ID = new AtomicLong(1);
  private final List<Account> accounts = new ArrayList<>();

  public AccountRepository() {
    save(new NewAccount("John Doe"));
    save(new NewAccount("Jane Doe"));
  }

  public Optional<Account> findById(long id) {
    return accounts.stream()
      .filter(p -> p.id() == id)
      .findFirst();
  }

  public List<Account> findAll() {
    return new ArrayList<>(accounts);
  }

  public Account save(NewAccount newAccount) {
    Account account = new Account(NEXT_ID.getAndIncrement(), newAccount.name());
    accounts.add(account);
    return account;
  }
}
