package top.icocoer.marketms.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Author: icocoer
 * Date: 2026-03-05
 */
public class User {
    private String name;
    private String id;
    private String passwordHash;
    private Integer credits;
    private Date registerTime;
    private BigDecimal balance;

    public User() {
    }

    public User(String name, String id, String passwordHash, Integer credits, Date registerTime, BigDecimal balance) {
        this.name = name;
        this.id = id;
        this.passwordHash = passwordHash;
        this.credits = credits;
        this.registerTime = registerTime;
        this.balance = balance;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(Integer credits) {
        this.credits = credits;
    }

    public Date getRegisterTime() {
        return registerTime;
    }

    public void setRegisterTime(Date registerTime) {
        this.registerTime = registerTime;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void addCredits(int add) {
        int base = credits == null ? 0 : credits;
        credits = base + add;
    }

    public boolean consumeCredits(int consume) {
        int base = credits == null ? 0 : credits;
        if (consume <= 0 || base < consume) {
            return false;
        }
        credits = base - consume;
        return true;
    }
}
