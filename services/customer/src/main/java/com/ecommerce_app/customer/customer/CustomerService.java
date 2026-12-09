package com.ecommerce_app.customer.customer;

import com.ecommerce_app.customer.exception.CustomerNotFoundException;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static java.lang.String.*;

@Service
@RequiredArgsConstructor
public class CustomerService {
  private final CustomerRepository repository;
  private final CustomerMapper mapper;

  public String createCustomer(CustomerRequest request) {
    var customer = this.repository.save(mapper.toCustomer(request));
    return customer.getId();
  }

  public void updateCustomer(CustomerRequest request) {
    var customer = this.repository.findById(request.id())
          .orElseThrow(() -> new CustomerNotFoundException(
                format("Cannot update Customer:: No customer found with the provided ID:: %s", request.id())
          ));

    mergerCustomer(customer, request);
    this.repository.save(customer);
  }

  private void mergerCustomer(Customer customer, CustomerRequest request) {
    if(StringUtils.isNotBlank(request.firstname())){
      customer.setFirstname(request.firstname());
    }

    if(StringUtils.isNotBlank(request.lastname())){
      customer.setLastname(request.lastname());
    }

    if(StringUtils.isNotBlank(request.email())){
      customer.setEmail(request.email());
    }

    if(request.address() != null){
      customer.setAddress(request.address());
    }
  }

  public List<CustomerResponse> findAllCustomers() {
    return this.repository.findAll()
          .stream()
          .map(this.mapper::fromCustomer)
          .collect(Collectors.toList());
  }

  public Boolean existsById(String customerId) {
    return this.repository.findById(customerId).isPresent();
  }

  public CustomerResponse findById(String customerId) {
    return this.repository.findById(customerId).map(mapper::fromCustomer)
          .orElseThrow(() -> new CustomerNotFoundException(
                format("No customer founded with provided ID:: %s", customerId)
          ));
  }

  public void deleteCustomer(String customerId) {
    this.repository.deleteById(customerId);
  }
}
