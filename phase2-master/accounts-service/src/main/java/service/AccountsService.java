package service;

import dao.AccountsDAO;
import graphql.AccountWiring;
import io.jooby.Jooby;
import io.jooby.ServerOptions;
import io.jooby.graphql.GraphQLModule;
import io.jooby.graphql.GraphQLPlaygroundModule;
import io.jooby.json.GsonModule;
import java.io.IOException;

/**
 * Phase 1 solution.
 *
 * @author Mark George <mark.george@otago.ac.nz>
 */
public class AccountsService extends Jooby {

	public AccountsService() {

		AccountsDAO dao = new AccountsDAO();

		setServerOptions(new ServerOptions().setPort(8084));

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
