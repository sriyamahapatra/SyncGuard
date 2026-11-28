
package com.syncguard.syncguard.Repository;

import com.syncguard.syncguard.Entity.Customer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCustomerId(Long customerId);

    @Query("SELECT c.customerId FROM Customer c WHERE c.customerId IN :ids")
    Set<Long> findExistingCustomerIds(@Param("ids") Collection<Long> ids);
}
