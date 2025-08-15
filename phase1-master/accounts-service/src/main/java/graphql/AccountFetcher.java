package graphql;

import dao.AccountDAO;
import domain.Account;
import graphql.schema.DataFetcher;
import graphql.schema.DataFetchingEnvironment;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AccountFetcher {

	private final AccountDAO dao;

	public AccountFetcher(AccountDAO dao) {
		this.dao = dao;
	}

	public DataFetcher getAllAccountsFetcher() {
		return (DataFetchingEnvironment dfe) -> {
			return dao.allAccounts();
		};
	}

	public DataFetcher getAccountByIdFetcher() {
		return (DataFetchingEnvironment dfe) -> {
			String id = dfe.getArgument("id");
			return dao.getById(id);
		};
	}

	public DataFetcher getAddAccountFetcher() {
		return (DataFetchingEnvironment dfe) -> {
                        Map map = dfe.getArgument("account");
			ObjectMapper mapper = new ObjectMapper();
			Account newAccount = mapper.convertValue(map, Account.class);
			return dao.addAccount(newAccount);
		};
	}

	public DataFetcher getChangeGroupFetcher() {
		return (DataFetchingEnvironment dfe) -> {
			String id = dfe.getArgument("id");
			String group = dfe.getArgument("group");
			return dao.changeGroup(id, group);
		};
	}

	public DataFetcher getDeleteAccountFetcher() {
		return (DataFetchingEnvironment dfe) -> {
			String id = dfe.getArgument("id");
			return dao.delete(id);
		};
	}

}
