/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package resources;

import io.jooby.Jooby;
import io.jooby.StatusCode;
import dao.CatalogueDAO;
import domain.Product;

/**
 *
 * @author lorbj721
 */
public class CatalogueResource extends Jooby {
	
	public CatalogueResource(CatalogueDAO dao) {

		path("/api/catalogue", () -> {

			get("", ctx -> {
				return dao.getCatalogue();
			});

			post("", ctx -> {
				Product product = ctx.body(Product.class);
				dao.addItem(product);

				// send the URI of the new item via the "location" header of the response
				return ctx
					 .setResponseHeader("location", ctx.getRequestURL() + "/product/" + product.getId())
					 .send(StatusCode.CREATED);
			});

		});
	}
	
}
