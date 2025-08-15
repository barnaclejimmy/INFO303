package graphql;

import dao.AccountDAO;
import graphql.schema.idl.RuntimeWiring;
import static graphql.schema.idl.TypeRuntimeWiring.newTypeWiring;

public class AccountWiring {

	private final AccountDAO dao;
 
	public AccountWiring(AccountDAO dao) {
		this.dao = dao;
	}
 
	public RuntimeWiring getWiring() {
		return RuntimeWiring
			.newRuntimeWiring()
			.type(
				newTypeWiring("AccountQuery")
					.dataFetcher("allAccounts", new AccountFetcher(dao).getAllAccountsFetcher())
					.dataFetcher("account", new AccountFetcher(dao).getAccountByIdFetcher())
			).type(
            	newTypeWiring("AccountMutation")
					.dataFetcher("addAccount", new AccountFetcher(dao).getAddAccountFetcher())
					.dataFetcher("changeGroup", new AccountFetcher(dao).getChangeGroupFetcher())
					.dataFetcher("deleteAccount", new AccountFetcher(dao).getDeleteAccountFetcher())
        	).build();
	}

}
