package com.semiramis.repo;

import com.semiramis.model.Customer;

public interface CustomerRepository extends ReadRepository<Customer> {
    /** Returns the customer with its generated id. */
    Customer save(Customer customer);
}
