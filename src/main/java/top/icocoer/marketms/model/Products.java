package top.icocoer.marketms.model;

import java.math.BigDecimal;

/**
 * Author: icocoer
 * Date: 2026-03-05
 */
public class Products {
    private String name;
    private BigDecimal price;
    private Integer count;

    public Products() {
    }

    public Products(String name, BigDecimal price, Integer count) {
        this.name = name;
        this.price = price;
        this.count = count;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
