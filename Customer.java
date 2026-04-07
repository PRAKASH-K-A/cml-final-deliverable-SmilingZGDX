public class Customer {

    private String customerCode;
    private String customerType;
    private String creditLimit;
    public String getCustomerType() {
    return customerType;
}
public String getcustomerCode() {
    return customerCode;
}
public String getcreditLimit() {
    return creditLimit;
}

    public Customer(String customerCode, String customerType, String creditLimit) {
        this.customerCode = customerCode;
        this.customerType = customerType;
        this.creditLimit = creditLimit;
    }
}