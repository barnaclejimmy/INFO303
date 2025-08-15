package server;

import io.jooby.Jooby;
import io.jooby.Route;
import io.jooby.ServerOptions;
import java.io.IOException;
import java.nio.file.Paths;

public class Server extends Jooby {

	public Server() {

		// handle favicons (sends a 404, but doesn't clutter up the log/output with 404 errors)
		get("/favicon.ico", Route.FAVICON);

		// serve anything in the static folder
		assets("/*", Paths.get("static"));
	}

	public static void main(String[] args) throws IOException {
		new Server()
			.setServerOptions(new ServerOptions().setPort(8081))
			.start();
	}

}
