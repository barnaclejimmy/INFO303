import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.samePropertyValuesAs;
import domain.Customer;
import domain.Sale;
import domain.SaleItem;
import domain.Summary;
import domain.Totals;
import api.DefaultApi;
import api.SalesApi;
import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;

public class SalesIntegrationTest {
    
        private final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl("http://localhost:8081")
            .addConverterFactory(GsonConverterFactory.create())
            .build();
        
        private DefaultApi defaultApi;
        private SalesApi salesApi;
        
        private Sale sale1;
        private Sale sale2;
        private Sale sale3;
        
	@BeforeEach
	public void setUp() throws IOException {
            defaultApi = retrofit.create(DefaultApi.class);
            salesApi = retrofit.create(SalesApi.class);
            
            Customer customer = new Customer();
            
            sale1 = new Sale();
            sale1.setId("01");
            sale1.setSaleDate("2023-1-1");
            customer.setId("A");
            customer.setFirstName("John");
            customer.setLastName("Doe");
            customer.setCustomerCode("code1");
            customer.setEmail("johndoe@email.com");
            customer.setGroup("VIP");
            sale1.setCustomer(customer);
            Totals totals1 = new Totals();
            totals1.setTotalPrice(BigDecimal.valueOf(10.0));
            totals1.setTotalTax(BigDecimal.valueOf(1.5));
            totals1.setTotalPayment(BigDecimal.valueOf(11.5));
            sale1.setTotals(totals1);
            SaleItem item1 = new SaleItem();
            item1.setProductId("alpha");
            item1.setQuantity(BigDecimal.valueOf(2.0));
            item1.setPrice(BigDecimal.valueOf(5.0));
            List<SaleItem> items1 = new ArrayList<>();
            items1.add(item1);
            sale1.setItems(items1);

            sale2 = new Sale();
            sale2.setId("02");
            sale2.setSaleDate("2023-2-2");
            sale2.setCustomer(customer); // KEEP SAME CUSTOMER
            Totals totals2 = new Totals();
            totals2.setTotalPrice(BigDecimal.valueOf(40.0));
            totals2.setTotalTax(BigDecimal.valueOf(6.0));
            totals2.setTotalPayment(BigDecimal.valueOf(46.0));
            sale2.setTotals(totals2);
            SaleItem item2 = new SaleItem();
            item2.setProductId("beta");
            item2.setQuantity(BigDecimal.valueOf(1.0));
            item2.setPrice(BigDecimal.valueOf(20.0));
            List<SaleItem> items2 = new ArrayList<>();
            items2.add(item2);
            SaleItem item3 = new SaleItem();
            item3.setProductId("gamma");
            item3.setQuantity(BigDecimal.valueOf(2.0));
            item3.setPrice(BigDecimal.valueOf(10.0));
            items2.add(item3);
            sale2.setItems(items2);

            sale3 = new Sale();
            sale3.setId("03");
            sale3.setSaleDate("2023-3-3");
            sale3.setCustomer(customer); // KEEP SAME CUSTOMER
            Totals totals3 = new Totals();
            totals3.setTotalPrice(BigDecimal.valueOf(100.0));
            totals3.setTotalTax(BigDecimal.valueOf(15.0));
            totals3.setTotalPayment(BigDecimal.valueOf(115.0));
            sale3.setTotals(totals3);
            SaleItem item4 = new SaleItem();
            item4.setProductId("delta");
            item4.setQuantity(BigDecimal.valueOf(1.0));
            item4.setPrice(BigDecimal.valueOf(100.0));
            List<SaleItem> items3 = new ArrayList<SaleItem>();
            items3.add(item4);
            sale3.setItems(items3);

            salesApi.postSales(sale1).execute();
            salesApi.postSales(sale2).execute();
	}

	@AfterEach
	public void cleanUp() throws IOException {
            defaultApi.deleteSalesId(sale1.getId()).execute();
            defaultApi.deleteSalesId(sale2.getId()).execute();
            defaultApi.deleteSalesId(sale3.getId()).execute();
	}

	@Test
	public void testAdd() throws IOException {
            Response<Void> createResponse = salesApi.postSales(sale3).execute();
            assertThat(createResponse.code(), is(201));
            Response<Sale> getResponse = defaultApi.getSalesId(sale3.getId()).execute();
            Sale returnedSale = getResponse.body();
            assertThat(returnedSale, samePropertyValuesAs(sale3));
            createResponse = salesApi.postSales(sale3).execute();
            assertThat(createResponse.code(), is(422));
	}

	@Test
	public void testGetAll() throws IOException {
            Response<List<Sale>> getResponse = salesApi.getSales().execute();
            List<Sale> returnedSales = getResponse.body();
            assertThat(getResponse.code(), is(200));
            assertThat(returnedSales, hasItems(sale1, sale2));
	}
        
        @Test
	public void testGetId() throws IOException {
            Response<Sale> getResponse = defaultApi.getSalesId(sale1.getId()).execute();
            Sale returnedSale = getResponse.body();
            assertThat(getResponse.code(), is(200));
            assertThat(returnedSale, is(sale1));
				assertThat(returnedSale, samePropertyValuesAs(sale1));
            
            getResponse = defaultApi.getSalesId(sale2.getId()).execute();
            returnedSale = getResponse.body();
            assertThat(getResponse.code(), is(200));
            assertThat(returnedSale, is(sale2));
            
            getResponse = defaultApi.getSalesId("04").execute();
            assertThat(getResponse.code(), is(404));
	}
        
        @Test
        public void testDelete() throws IOException {
            Response<Sale> getResponse = defaultApi.getSalesId(sale1.getId()).execute();
            assertThat(getResponse.code(), is(200));
	    Response<Sale> deleteResponse = defaultApi.deleteSalesId(sale1.getId()).execute();
            assertThat(deleteResponse.code(), is(204));
            
            Response<Sale> getDeleted = defaultApi.getSalesId(sale1.getId()).execute();
            assertThat(getDeleted.code(), is(404));
            
            getResponse = defaultApi.getSalesId(sale2.getId()).execute();
            assertThat(getResponse.code(), is(200));
	    deleteResponse = defaultApi.deleteSalesId(sale2.getId()).execute();
            assertThat(deleteResponse.code(), is(204));
            
            getDeleted = defaultApi.getSalesId(sale2.getId()).execute();
            assertThat(getDeleted.code(), is(404));
        }
        
        @Test
        public void testGetCustomer() throws IOException {
            Response<List<Sale>> getResponse = defaultApi.getSalesCustomerId(sale1.getCustomer().getId()).execute();
            List<Sale> returnedSales = getResponse.body();
            assertThat(getResponse.code(), is(200));
            assertThat(returnedSales, hasItems(sale1, sale2));
            
            getResponse = defaultApi.getSalesCustomerId("B").execute();
            assertThat(getResponse.code(), is(404));
        }
        
        @Test
        public void testGetSummary() throws IOException {
            Response<Summary> getResponse = defaultApi.getSalesCustomerIdSummary(sale1.getCustomer().getId()).execute();
            Summary returnedSummary = getResponse.body();
            assertThat(getResponse.code(), is(200));
            assertThat(returnedSummary.getNumberOfSales(), is(new BigDecimal("2")));
            assertThat(returnedSummary.getTotalPayment(), is(new BigDecimal("57.5")));
            assertThat(returnedSummary.getGroup(), is("VIP"));
            
            getResponse = defaultApi.getSalesCustomerIdSummary("B").execute();
            assertThat(getResponse.code(), is(404));
        }
        
        @Test
        public void testChainedOperations() throws IOException {
            // add sale3 and verify
            Response<Void> createResponse = salesApi.postSales(sale3).execute();
            assertThat(createResponse.code(), is(201));
            Response<Sale> getResponse1 = defaultApi.getSalesId(sale3.getId()).execute();
            Sale returnedSale = getResponse1.body();
            assertThat(returnedSale, samePropertyValuesAs(sale3));
            
            // check all 3 sale objects are in storage
            Response<List<Sale>> getResponse2 = salesApi.getSales().execute();
            List<Sale> returnedSales1 = getResponse2.body();
            assertThat(getResponse2.code(), is(200));
            assertThat(returnedSales1, hasItems(sale1, sale2, sale3));
            
            // check customer summary for correct sum of all sales
            Response<Summary> getResponse3 = defaultApi.getSalesCustomerIdSummary(sale1.getCustomer().getId()).execute();
            Summary returnedSummary1 = getResponse3.body();
            assertThat(getResponse3.code(), is(200));
            assertThat(returnedSummary1.getNumberOfSales(), is(BigDecimal.valueOf(3)));
            assertThat(returnedSummary1.getTotalPayment(), is(BigDecimal.valueOf(172.5)));
            assertThat(returnedSummary1.getGroup(), is("VIP"));
            
            // delete sale2
            Response<Sale> getResponse4 = defaultApi.getSalesId(sale2.getId()).execute();
            assertThat(getResponse4.code(), is(200));
	    Response deleteResponse = defaultApi.deleteSalesId(sale2.getId()).execute();
            assertThat(deleteResponse.code(), is(204));
            
            // get sales for customer A, sale2 should be deleted
            Response<List<Sale>> getResponse5 = defaultApi.getSalesCustomerId(sale1.getCustomer().getId()).execute();
            List<Sale> returnedSales2 = getResponse5.body();
            assertThat(getResponse5.code(), is(200));
            assertThat(returnedSales2, hasItems(sale1, sale3));
            
            // check customer summary again to confirm sums adjusted after sale2 deleted
            Response<Summary> getResponse6 = defaultApi.getSalesCustomerIdSummary(sale1.getCustomer().getId()).execute();
            Summary returnedSummary2 = getResponse6.body();
            assertThat(getResponse6.code(), is(200));
            assertThat(returnedSummary2.getNumberOfSales(), is(BigDecimal.valueOf(2)));
            assertThat(returnedSummary2.getTotalPayment(), is(BigDecimal.valueOf(126.5)));
            assertThat(returnedSummary2.getGroup(), is("VIP"));
        }
        
}
