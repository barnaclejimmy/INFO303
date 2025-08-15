package domain;

import java.util.ArrayList;

public class Sale implements Comparable<Sale> {

    private String id;
    private String saleDate;
    private Customer customer;
    private Totals totals;
    private ArrayList<SaleItem> items;

    public Sale(String id, String saleDate, Customer customer, Totals totals, ArrayList<SaleItem> items) {
        this.id = id;
        this.saleDate = saleDate;
        this.customer = customer;
        this.totals = totals;
        this.items = items;
    }

    public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}

    public String getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(String saleDate) {
        this.saleDate = saleDate;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Totals getTotals() {
        return totals;
    }

    public void setTotals(Totals totals) {
        this.totals = totals;
    }

    public ArrayList<SaleItem> getItems() {
        return items;
    }

    public void setItems(ArrayList<SaleItem> items) {
        this.items = items;
    }

    @Override
	public String toString() {
		return "Sale{id=" + id + ",saleDate=" + saleDate + "customer=" + customer + ",totals=" + totals  + ",items=" + items + '}';
	}

    @Override
	public int compareTo(Sale other) {
		return this.id.compareTo(other.getId());
	}

}
