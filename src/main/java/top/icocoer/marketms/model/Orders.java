package top.icocoer.marketms.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Author: icocoer
 * Date: 2026-03-05
 */
public class Orders {
    private String id;
    private String userId;
    private String productName;
    private Integer count;
    private BigDecimal amount;
    private Date orderTime;
    private String orderType;

    public Orders() {
    }

    public Orders(String id, String userId, String productName, Integer count, BigDecimal amount, Date orderTime, String orderType) {
        this.id = id;
        this.userId = userId;
        this.productName = productName;
        this.count = count;
        this.amount = amount;
        this.orderTime = orderTime;
        this.orderType = orderType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Date getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }
}
