package dao;

import domain.Account;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;
import com.google.common.collect.Multimap;
import com.google.common.collect.TreeMultimap;

/**
 *
 * @author lorbj721
 */
public class AccountDAO {
	
	private static final Map<String, Account> accountsById = new TreeMap<>();
	private static final Multimap<String, Account> accountsByGroup = TreeMultimap.create();
	
	// ~~~REPLACE LATER WITH PROPER COMMENTS~~~
	// service operations as in spec 3.3.2:
	// 1!
	public final Account addAccount(Account newAccount) {
		accountsById.put(newAccount.getId(), newAccount);
		accountsByGroup.put(newAccount.getGroup(), newAccount);
		return newAccount;
	}
	
	// 2!
	public Collection<Account> allAccounts() {
		return new ArrayList<>(accountsById.values());
	}
	
	// 3!
	public Account getById(String id) {
		return accountsById.get(id);
	}
	
	// 4!
	public Account changeGroup(String id, String group) {
		Account account = accountsById.get(id);
		accountsByGroup.remove(account.getGroup(), account);
		account.setGroup(group);
		accountsByGroup.put(account.getGroup(), account);
		return account;
	}
	
	// 5!
	public Account delete(String id) {
		Account deleted = accountsById.get(id);
		accountsById.remove(deleted.getId(), deleted);
		accountsByGroup.remove(deleted.getGroup(), deleted);
		return deleted;
	}
	
}
