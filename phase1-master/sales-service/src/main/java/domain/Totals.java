package domain;

public class Totals {

    private Double totalPrice;
    private Double totalTax;
    private Double totalPayment;

    public Totals(Double totalPrice, Double totalTax) {
        this.totalPrice = totalPrice;
        this.totalTax = totalTax;
        this.totalPayment = this.totalPrice + this.totalTax;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public Double getTotalTax() {
        return totalTax;
    }

    public void setTotalTax(Double totalTax) {
        this.totalTax = totalTax;
    }

    public Double getTotalPayment() {
        return totalPayment;
    }

    public void setTotalPayment(Double totalPayment) {
        this.totalPayment = totalPayment;
    }

    @Override
	public String toString() {
		return "Totals{totalPrice=" + totalPrice + ",totalTax=" + totalTax + "totalPayment=" + totalPayment + '}';
	}

}
