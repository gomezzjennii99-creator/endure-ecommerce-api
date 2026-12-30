package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yearup.models.OrderLineItem;

@Repository
//uses JpaRepository's built-in save() method to store each purchased product in the order_line_items table
public interface OrderLineItemRepository extends JpaRepository<OrderLineItem, Integer>
{

}