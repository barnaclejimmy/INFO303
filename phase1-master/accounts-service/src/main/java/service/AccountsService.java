package service;

import graphql.AccountWiring;
import dao.AccountDAO;
import io.jooby.Jooby;
import io.jooby.ServerOptions;
import io.jooby.graphql.GraphQLModule;
import io.jooby.graphql.GraphQLPlaygroundModule;
import io.jooby.json.GsonModule;
import java.io.IOException;

public class AccountsService extends Jooby {

	public AccountsService() {
                AccountDAO dao = new AccountDAO();

		setServerOptions(new ServerOptions().setPort(8082));

		install(new GsonModule());
		install(new GraphQLModule(new AccountWiring(dao).getWiring()));
		install(new GraphQLPlaygroundModule());

		get("/", (ctx) -> ctx.sendRedirect("/graphql"));
	}

	public static void main(String[] args) throws IOException {
		System.out.println("\n\n****** Accounts Service ******\n\n");
		new AccountsService().start();
	}

}
