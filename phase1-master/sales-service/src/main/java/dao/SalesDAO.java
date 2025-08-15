package dao;

import domain.Sale;
import domain.Summary;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;
import com.google.common.collect.Multimap;
import com.google.common.collect.TreeMultimap;

public  class SalesDAO {

    private static final Map<String, Sale> salesById = new TreeMap<>();
	private static final Multimap<String, Sale> salesByCustomer = TreeMultimap.create();

    // ~~~REPLACE LATER WITH PROPER COMMENTS~~~
	// service operations as in spec 3.3.1:
	// 1!
    public final Sale addSale(Sale sale) {
        salesById.put(sale.getId(), sale);
        salesByCustomer.put(sale.getCustomer().getId(), sale);
        return sale;
    }

    // 2!
    public Collection<Sale> getSales() {
        return new ArrayList<>(salesById.values());
    }

    // 3!
    public Sale getById(String id) {
        return salesById.get(id);
    }

    // 4!
    public Sale delete(String id) {
        Sale deleted = salesById.get(id);
        salesById.remove(deleted.getId(), deleted);
        salesByCustomer.remove(deleted.getCustomer().getId(), deleted);
        return deleted;
    }

    // 5!
    public Collection<Sale> getSalesOfCustomer(String id) {
        return salesByCustomer.get(id);
    }
    
    // 6!
    public Summary getSummaryOfCustomer(String id) {
        Collection<Sale> customerSales = salesByCustomer.get(id);
        Integer numberOfSales = customerSales.size();
        Double totalPayment = Double.valueOf(0);
        for (Sale sale : customerSales) {
            totalPayment += sale.getTotals().getTotalPayment();
        }
        String group = customerSales.iterator().next().getCustomer().getGroup();
        return new Summary(numberOfSales, totalPayment, group);
    }
    
    public boolean exists(String id) {
        return salesById.containsKey(id);
    }
    
    public boolean existsCustomer(String id) {
        return salesByCustomer.containsKey(id);
    }
    
}
