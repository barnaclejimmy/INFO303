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
public class ProductResource extends Jooby {
	
	public ProductResource(CatalogueDAO dao) {

		path("/api/catalogue/product", () -> {

			get("/{id}", ctx -> {
				String id = ctx.path("id").value();

				if (dao.exists(id)) {
					return dao.getById(id);
				} else {
					return ctx.send(StatusCode.NOT_FOUND);
				}

			});

			delete("/{id}", ctx -> {
				String id = ctx.path("id").value();

				if (dao.exists(id)) {
					dao.delete(id);
					return ctx.send(StatusCode.NO_CONTENT);
				} else {
					return ctx.send(StatusCode.NOT_FOUND);
				}
			});

			put("/{id}", ctx -> {
				String id = ctx.path("id").value();
				Product product = ctx.body().to(Product.class);

				// make sure the ids match an existing product or there is a conflict that will likely cause data corruption in the database (identifying keys should always be immutable)
				if (id.equals(product.getId()) && dao.exists(id)) {
					dao.updateItem(id, product);
					return ctx.send(StatusCode.NO_CONTENT);
				} else {
					return ctx.send(StatusCode.NOT_FOUND);
				}
			});

		});

	}
}
