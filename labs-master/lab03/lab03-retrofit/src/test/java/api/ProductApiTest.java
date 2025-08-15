package api;

import domain.Product;
import java.io.IOException;
import java.math.BigDecimal;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.samePropertyValuesAs;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ProductApiTest {
	
   private final Retrofit retrofit = new Retrofit.Builder()
           .baseUrl("http://localhost:8080/api/")
           .addConverterFactory(GsonConverterFactory.create())
           .build();
	
	private CatalogueApi catalogueApi;
   private ProductApi productApi;

   private Product prod1;
   private Product prod2;
   private Product prod3;

   @BeforeEach
   public void setUp() throws IOException {
      catalogueApi = retrofit.create(CatalogueApi.class);
      productApi = retrofit.create(ProductApi.class);

      prod1 = new Product();
      prod1.setId("p1");
      prod1.setName("p1_name");
      prod1.setDescription("p1_desc");
      prod1.setRetailPrice(new BigDecimal("1.00"));

      prod2 = new Product();
      prod2.setId("p2");
      prod2.setName("p2_name");
      prod2.setDescription("p2_desc");
      prod2.setRetailPrice(new BigDecimal("2.00"));

      prod3 = new Product();
      prod3.setId("p3");
      prod3.setName("p3_name");
      prod3.setDescription("p3_desc");
      prod3.setRetailPrice(new BigDecimal("3.00"));

      // POST p1 and p2 to service (leave p3 for other testing the POST method)
      catalogueApi.addNewProduct(prod1).execute();
      catalogueApi.addNewProduct(prod2).execute();
		catalogueApi.addNewProduct(prod3).execute();
   }

   @AfterEach
   public void tearDown() throws IOException {
      productApi.deleteProduct(prod1.getId()).execute();
      productApi.deleteProduct(prod2.getId()).execute();
      productApi.deleteProduct(prod3.getId()).execute();
   }

   @Test
   public void testDeleteProduct() throws IOException {
		// get to make sure exists
      Response<Product> getResponse = productApi.getProduct(prod1.getId()).execute();
		// check for 200 response
      assertThat(getResponse.code(), is(200));
		// delete the product
		Response<Void> deleteResponse = productApi.deleteProduct(prod1.getId()).execute();
		// check for 204 response
      assertThat(deleteResponse.code(), is(204));
		// get to make sure it was deleted
      Response<Product> getDeleted = productApi.getProduct(prod1.getId()).execute();
		// check for 404 response
      assertThat(getDeleted.code(), is(404));
	}

   @Test
   public void testGetProduct() throws IOException {
		// call method
      Response<Product> getResponse = productApi.getProduct(prod2.getId()).execute();
		// check for 200 response
      assertThat(getResponse.code(), is(200));
		// get the product from the response body
      Product returnedProduct = getResponse.body();
      // check that returned product has the correct properties
      assertThat(returnedProduct, samePropertyValuesAs(prod2));
	}

   @Test
   public void testUpdateProduct() throws IOException {
		// change name of product
		prod3.setName("NEW NAME");
		// put product
		Response<Void> putResponse = productApi.updateProduct(prod3.getId(), prod3).execute();
		// check for 204 response
		assertThat(putResponse.code(), is(204));
		// get same product
		Response<Product> getResponse = productApi.getProduct(prod3.getId()).execute();
		// check for 200 response
      assertThat(getResponse.code(), is(200));
		// get the product from the response body
      Product returnedProduct = getResponse.body();
      // check that returned product has the correct properties
      assertThat(returnedProduct, samePropertyValuesAs(prod3));
		// change id of product
		prod1.setId("NEW ID");
		// put product
		Response<Void> failResponse = productApi.updateProduct("p1", prod1).execute();
		// check for 409 response
		assertThat(failResponse.code(), is(409));
   }

}