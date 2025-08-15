/*
* Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
* Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package router;

import java.io.IOException;
import org.apache.camel.CamelContext;
import org.apache.camel.builder.component.ComponentsBuilderFactory;
import org.apache.camel.impl.DefaultCamelContext;

/**
 *
 * @author lorbj721
 */
public class StartRouter {

	/**
	 * @param args the command line arguments
	 * @throws java.io.IOException
	 */
	public static void main(String[] args) throws IOException, Exception, Exception {
		// create default context
		CamelContext camel = new DefaultCamelContext();

		// configure ActiveMQ component
		ComponentsBuilderFactory.activemq()
			.brokerURL("tcp://localhost:61616") // location of ActiveMQ server
			.transferExchange(true) // transfer entire exchange
			.trustAllPackages(true) // allow objects from all classes to be sent
			.register(camel, "jms"); // register ActiveMQ has JMS handler

		// turn exchange tracing on or off (false is off)
		camel.setTracing(false);

		// enable stream caching so that things like loggers don't consume the messages
		camel.setStreamCaching(true);

		// create and add the builder(s)
		camel.addRoutes(new MyRouteBuilder());

		// start routing
		System.out.println("Starting router...");
		camel.start();
		System.out.println("... ready.  Press enter to shutdown.");
		System.in.read();
		camel.stop();
	}

}
