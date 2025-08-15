/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package replicator;

import com.google.gson.Gson;
import domain.ShoppingItem;
import domain.ShoppingList;
import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.component.ComponentsBuilderFactory;
import org.apache.camel.impl.DefaultCamelContext;

/**
 *
 * @author lorbj721
 */
public class ReplicatingClient {

	/**
	 * @param args the command line arguments
	 */
	public static void main(String[] args) {
				// create default context
		CamelContext camel = new DefaultCamelContext();

		// configure ActiveMQ component
		ComponentsBuilderFactory.activemq()
			.brokerURL("tcp://localhost:61616") // location of ActiveMQ server
			.transferExchange(true) // transfer entire exchange
			.trustAllPackages(true) // allow objects from all classes to be sent
			.register(camel, "jms");             // register ActiveMQ has JMS handler

		// turn exchange tracing on or off (false is off)
		camel.setTracing(false);

		// enable stream caching so that things like loggers don't consume the messages
		camel.setStreamCaching(true);

		// create message producer
		ProducerTemplate producer = camel.createProducerTemplate();

		// context must be started before we can send messages
		camel.start();
		
		ShoppingItem item1 = new ShoppingItem("Bread", "Bread");
		ShoppingItem item2 = new ShoppingItem("Cheese", "Cheese");
		ShoppingList shoppingList = new ShoppingList();
		shoppingList.addItem(item1);
		shoppingList.addItem(item2);
		String json = new Gson().toJson(shoppingList);

		// send a message
		producer.sendBody("jms:queue:somewhere", json);

		// stop context since we don't want the client to hang around forever
		camel.stop();
	}
	
}
