/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package router;

import org.apache.camel.ExchangePattern;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.Exchange;
import org.apache.camel.model.dataformat.JsonLibrary;
import domain.Customer;
import java.util.Map;

/**
 *
 * @author lorbj721
 */
public class AccountRouteBuilder extends RouteBuilder {

    @Override
    public void configure() {
        // create HTTP endpoint for receiving messages via HTTP
        from("jetty:http://localhost:8082?enableCORS=true")
                // make message in-only so web browser doesn't have to wait on a non-existent response
                .setExchangePattern(ExchangePattern.InOnly)
                .convertBodyTo(String.class)
                .unmarshal().json(JsonLibrary.Gson, Map.class)
                .bean(CustomerCreator.class, "createCustomer(${body[email]},${body[username]},${body[firstName]},${body[lastName]})")
                .to("jms:queue:send-to-vend");
        
        // send to vend
        from("jms:queue:send-to-vend")
                // marshal to JSON
                .marshal().json(JsonLibrary.Gson) // only necessary if the message is an object, not JSON
                // remove headers so they don't get sent to Vend
                .removeHeaders("*")
                // add authentication token to authorization header
                .setHeader("Authorization", constant("Bearer KiQSsELLtocyS2WDN5w5s_jYaBpXa0h2ex1mep1a"))
                .setHeader(Exchange.CONTENT_TYPE).constant("application/json")
                // set HTTP method
                .setHeader(Exchange.HTTP_METHOD, constant("POST"))
                // send it
                .to("https://info303otago.vendhq.com/api/2.0/customers?throwExceptionOnFailure=false")
                // handle response
                .choice()
                    .when().simple("${header.CamelHttpResponseCode} == '201'") // change to 200 for PUT
                        .convertBodyTo(String.class)
                        .to("jms:queue:vend-response")
                .otherwise()
                    .log("ERROR RESPONSE ${header.CamelHttpResponseCode} ${body}")
                    .convertBodyTo(String.class)
                    .to("jms:queue:vend-error")
                .endChoice();
        
        // finally, send to graphql
        from("jms:queue:vend-response")
                .unmarshal().json(JsonLibrary.Gson, Map.class)
                .toD("graphql://http://localhost:8084/graphql?query=mutation{addAccount(account:{id:\"${body[data][id]}\",email:\"${body[data][email]}\",username:\"${body[data][customer_code]}\",firstName:\"${body[data][first_name]}\",lastName:\"${body[data][last_name]}\",group:\"${body[data][customer_group_id]}\"}){id}}");
    }
    
    // quickly create customer class with data from ajax client
    protected static class CustomerCreator {
        protected static Customer createCustomer(String email, String username, String firstName, String lastName) {
            Customer customer = new Customer();
            customer.setEmail(email);
            customer.setCustomerCode(username);
            customer.setFirstName(firstName);
            customer.setLastName(lastName);
            customer.setGroup("0afa8de1-147c-11e8-edec-2b197906d816");
            return customer;
        }
    }

}
