package org.sid.billingservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.sid.billingservice.model.Customer;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@NoArgsConstructor @AllArgsConstructor @Getter @Setter @Builder
public class Bill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Date billingDate;
    private long customerId;
    @OneToMany (mappedBy = "bill")
    private List<ProductItem> productItems = new ArrayList<>();
    @Transient
    Customer customer;

    public double getTotal() {
        double total = 0;
        for (ProductItem productItem : productItems) {
            total += productItem.getProduct().getPrice() * productItem.getQuantity();
        }
        return total;
    }
}

