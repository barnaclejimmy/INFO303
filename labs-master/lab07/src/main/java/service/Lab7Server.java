package service;

import dao.CatalogueDAO;
import io.jooby.Jooby;
import io.jooby.ServerOptions;
import io.jooby.json.GsonModule;
import resource.CatalogueResource;
import io.jooby.pac4j.Pac4jModule;
import auth.CatalogueAuthenticator;
import org.pac4j.http.client.direct.DirectBasicAuthClient;
import auth.RouteAuthoriser;
import java.util.Set;
import org.pac4j.core.exception.http.UnauthorizedAction;
import org.pac4j.core.exception.http.ForbiddenAction;
import io.jooby.StatusCode;
import org.pac4j.oidc.config.KeycloakOidcConfiguration;
import org.pac4j.oidc.client.KeycloakOidcClient;

public class Lab7Server extends Jooby {

	public Lab7Server() {

		// define roles for the service operations
		RouteAuthoriser routeAuthoriser = new RouteAuthoriser()
			.addRoute("/api/catalogue", "POST", Set.of("MANAGER"))
			.addRoute("/api/catalogue", "GET", Set.of("MANAGER", "AUTHENTICATED_USER"))
			.addRoute("/api/catalogue/product/*", "DELETE", Set.of("MANAGER"))
			.addRoute("/api/catalogue/product/*", "GET", Set.of("MANAGER", "AUTHENTICATED_USER"));
		/*
		Pac4jModule pac4j = new Pac4jModule().client(routeAuthoriser, joobyCfg -> {
			return new DirectBasicAuthClient(new CatalogueAuthenticator());
		});
		 */
		Pac4jModule pac4j = new Pac4jModule().client(routeAuthoriser, joobyCfg -> {
			KeycloakOidcConfiguration config = new KeycloakOidcConfiguration();
			config.setRealm("lab7_realm");
			config.setClientId("lab7_client");
			config.setBaseUri("http://localhost:8080");
			config.setSecret("3CbzSiXFu0S1ApvaJAPk88hG1PviU8vS");
			KeycloakOidcClient client = new KeycloakOidcClient(config);
			return client;
		});

		CatalogueDAO dao = new CatalogueDAO();

		install(new GsonModule());

		install(pac4j);

		mount(new CatalogueResource(dao));

		// suppress output on authentication failure
		error(UnauthorizedAction.class, (ctx, cause, statusCode) -> {
			ctx.send(StatusCode.UNAUTHORIZED);
		});

		// suppress output on authorisation failure
		error(ForbiddenAction.class, (ctx, cause, statusCode) -> {
			ctx.send(StatusCode.FORBIDDEN);
		});

	}

	public static void main(String[] args) {
		new Lab7Server()
			.setServerOptions(new ServerOptions().setPort(8081))
			.start();
	}

}
