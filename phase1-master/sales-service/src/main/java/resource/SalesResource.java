package resource;
     
import dao.SalesDAO;
import domain.Sale;
import io.jooby.Jooby;
import io.jooby.StatusCode;
 
public class SalesResource extends Jooby {

    public SalesResource(SalesDAO dao) {

        path("/sales", () -> {

            get("", ctx -> {
                return dao.getSales();
            });

            post("", ctx -> {
                Sale sale = ctx.body().to(Sale.class);
                if (!dao.exists(sale.getId())) {
                    dao.addSale(sale);
                    ctx.send(StatusCode.CREATED);
                } else {
                    ctx.send(StatusCode.UNPROCESSABLE_ENTITY);
                }
                return ctx;
            });

        });

        path("/sales/{id}", () -> { 

            before(ctx -> {
                String id = ctx.path("id").value();
                if (!dao.exists(id)) {
                    ctx.send(StatusCode.NOT_FOUND);
                }
            });

            get("", ctx -> {
                String id = ctx.path("id").value();
                return dao.getById(id);
            });

            delete("", ctx -> {
                String id = ctx.path("id").value();
                dao.delete(id);
                return ctx.send(StatusCode.NO_CONTENT);
            });

        });

        path("/sales/customer/{id}", () -> {

            before(ctx -> {
                String id = ctx.path("id").value();
                if (!dao.existsCustomer(id)) {
                    ctx.send(StatusCode.NOT_FOUND);
                }
            });

            get("", ctx -> {
                String id = ctx.path("id").value();
                return dao.getSalesOfCustomer(id);
            });

        });
        
        path("/sales/customer/{id}/summary", () -> {

            before(ctx -> {
                String id = ctx.path("id").value();
                if (!dao.existsCustomer(id)) {
                    ctx.send(StatusCode.NOT_FOUND);
                }
            });

            get("", ctx -> {
                String id = ctx.path("id").value();
                return dao.getSummaryOfCustomer(id);
            });
                    
        });

    }

}
