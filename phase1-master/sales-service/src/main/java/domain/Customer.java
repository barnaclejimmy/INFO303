package domain;

public class Customer implements Comparable<Customer> {

    private String id;
    private String firstName;
    private String lastName;
    private String customerCode;
    private String email;
    private String group;

    public Customer(String id, String firstName, String lastName, String customerCode, String email, String group) {
	this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.customerCode = customerCode;
        this.email = email;
        this.group = group;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    @Override
    public String toString() {
        return "Customer{id=" + id + ",firstName=" + firstName + ",lastName=" + lastName + ",customerCode=" + customerCode + ",email=" + email + ",group=" + group + '}';
    }

    @Override
    public int compareTo(Customer other) {
        return this.id.compareTo(other.getId());
    }

}
