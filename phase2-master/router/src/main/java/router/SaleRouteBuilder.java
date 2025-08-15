/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package router;

import domain.Customer;
import domain.Sale;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;

/**
 *
 * @author lorbj721
 */
public class SaleRouteBuilder extends RouteBuilder  {
    
    @Override
    public void configure() {
        from ("jms:queue:new-sale")
                .setProperty("username").jsonpath("$.customer.customer_code")
                .setProperty("group").jsonpath("$.customer.customer_group_id")
                .setProperty("email").jsonpath("$.customer.email")
                .setProperty("firstName").jsonpath("$.customer.first_name")
                .setProperty("lastName").jsonpath("$.customer.last_name")
                .setProperty("id").jsonpath("$.customer_id")
                .unmarshal().json(JsonLibrary.Gson, Sale.class)
                .marshal().json(JsonLibrary.Gson)
                .removeHeaders("*")
                .setHeader(Exchange.HTTP_METHOD, constant("POST"))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .to("http://localhost:8083/api/sales")
                .to("jms:queue:sales-response");
        
        from ("jms:queue:sales-response")
                .setBody().constant(null)
                .removeHeaders("*")
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .toD("http://localhost:8083/api/sales/customer/${exchangeProperty.id}/summary")
                .to("jms:queue:summary-response");
        
        from ("jms:queue:summary-response")
                .setBody().jsonpath("$.group")
                .bean(GroupConverter.class, "convertGroup(${body})")
                .filter().simple("${body} != ${exchangeProperty.group}")
                    .setProperty("group").simple("${body}")
                    .to("jms:queue:update-group");
        
        from ("jms:queue:update-group")
                // update group on graphql
                .toD("graphql://http://localhost:8084/graphql?query=mutation{changeGroup(id:\"${exchangeProperty.id}\",newGroup:\"${exchangeProperty.group}\"){id}}")
                // PROCESS FOR VEND
                .bean(CustomerCreator.class, "createCustomer(${exchangeProperty.email},${exchangeProperty.username},${exchangeProperty.firstName},${exchangeProperty.lastName},${exchangeProperty.group})")
                .marshal().json(JsonLibrary.Gson)
                .removeHeaders("*")
                .setHeader("Authorization", constant("Bearer KiQSsELLtocyS2WDN5w5s_jYaBpXa0h2ex1mep1a"))
                .setHeader(Exchange.CONTENT_TYPE).constant("application/json")
                .setHeader(Exchange.HTTP_METHOD, constant("PUT"))
                // send it
                .toD("https://info303otago.vendhq.com/api/2.0/customers/${exchangeProperty.id}?throwExceptionOnFailure=false")
                // handle response
                .choice()
                    .when().simple("${header.CamelHttpResponseCode} == '200'") // change to 200 for PUT
                        .convertBodyTo(String.class)
                        .to("jms:queue:vend-response")
                .otherwise()
                    .log("ERROR RESPONSE ${header.CamelHttpResponseCode} ${body}")
                    .convertBodyTo(String.class)
                    .to("jms:queue:vend-error")
                .endChoice();
    }
    
    public static class GroupConverter {
        public static String convertGroup(String group) {
            return group.equals("VIP Customers") ? "0afa8de1-147c-11e8-edec-201e0f00872c" : "0afa8de1-147c-11e8-edec-2b197906d816";
        }
    }
    
    protected static class CustomerCreator {
        protected static Customer createCustomer(String email, String username, String firstName, String lastName, String group) {
            Customer customer = new Customer();
            customer.setEmail(email);
            customer.setCustomerCode(username);
            customer.setFirstName(firstName);
            customer.setLastName(lastName);
            customer.setGroup(group);
            return customer;
        }
    }

}
