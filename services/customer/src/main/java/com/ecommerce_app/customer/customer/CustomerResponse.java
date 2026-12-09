package com.ecommerce_app.customer.customer;

public record CustomerResponse(
      String id,
      String firstname,
      String lastname,
      String email,
      Address address
) {
}
