package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.Order;

//handles database operations for the orders table
@Repository
//By extending JpaRepository, we get built-in methods - ike save() and findById() without writing SQL.
//Order is the model and Integer is the ID typ
public interface OrderRepository extends JpaRepository<Order, Integer> {


}