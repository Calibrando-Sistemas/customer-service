package com.gage.customer.service.service;

import com.gage.customer.service.persistence.entity.CustomerEntity;
import com.gage.customer.service.persistence.entity.RegionEntity;
import com.gage.customer.service.persistence.repository.CustomerRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CustomerEntity> findCustomerAll() {

        return customerRepository.findAllWithRegion();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerEntity> findCustomersByRegion(Long idRegion) {
        return customerRepository.findByRegionIdWithRegion(idRegion);
    }

    @Override
    @Transactional
    public CustomerEntity createCustomer(CustomerEntity customer) {

        CustomerEntity customerDB = customerRepository.findByNumberID (customer.getNumberID());

        if (customerDB != null) {
            return customerRepository.findByIdWithRegion(customerDB.getId())
                    .orElseThrow();
        }

        customer.setState("CREATED");

        CustomerEntity saved = customerRepository.save(customer);

        return customerRepository.findByIdWithRegion(saved.getId())
                .orElseThrow();
    }

    @Override
    @Transactional
    public CustomerEntity updateCustomer(CustomerEntity customer) {
        CustomerEntity customerDB = customerRepository
                .findByIdWithRegion(customer.getId())
                .orElse(null);

        if (customerDB == null){
            return  null;
        }
        customerDB.setFirstName(customer.getFirstName());
        customerDB.setLastName(customer.getLastName());
        customerDB.setEmail(customer.getEmail());
        customerDB.setPhotoUrl(customer.getPhotoUrl());

        customerRepository.save(customerDB);

        return customerRepository.findByIdWithRegion(customerDB.getId())
                .orElseThrow();
    }

    @Override
    public CustomerEntity deleteCustomer(CustomerEntity customer) {
        CustomerEntity customerDB = customerRepository
                .findByIdWithRegion(customer.getId())
                .orElse(null);

        if (customerDB == null){
            return  null;
        }

        customerDB.setState("DELETED");

        customerRepository.save(customerDB);

        return customerRepository.findByIdWithRegion(customerDB.getId())
                .orElseThrow();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerEntity getCustomer(Long id) {
        return customerRepository.findByIdWithRegion(id).orElse(null);
    }
}
