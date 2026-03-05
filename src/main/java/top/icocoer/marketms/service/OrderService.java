package top.icocoer.marketms.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;
import top.icocoer.marketms.dto.OrdersDto;
import top.icocoer.marketms.dto.UserDto;
import top.icocoer.marketms.model.Orders;
import top.icocoer.marketms.model.Products;
import top.icocoer.marketms.model.User;

public class OrderService {

    private static final int CREDIT_RATE = 10;

    private final ProductService productService = new ProductService();
    private final OrdersDto ordersDto = new OrdersDto();
    private final UserDto userDto = new UserDto();
    private final Random random = new Random();

    public String buyProduct(User user, String productName, int count) {
        if (user == null || productName == null || productName.isBlank() || count <= 0) {
            return "参数不正确";
        }

        Products product = productService.findProduct(productName);
        if (product == null) {
            return "商品不存在";
        }

        int stock = product.getCount() == null ? 0 : product.getCount();
        if (stock < count) {
            return "库存不足";
        }

        BigDecimal unitPrice = product.getPrice() == null ? BigDecimal.ZERO : product.getPrice();
        BigDecimal totalCost = unitPrice.multiply(BigDecimal.valueOf(count));

        BigDecimal balance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        if (balance.compareTo(totalCost) < 0) {
            return "余额不足";
        }

        boolean stockUpdated = productService.consumeStock(productName, count);
        if (!stockUpdated) {
            return "库存更新失败，请重试";
        }

        user.setBalance(balance.subtract(totalCost));
        int addCredits = totalCost.multiply(BigDecimal.valueOf(CREDIT_RATE)).setScale(0, RoundingMode.DOWN).intValue();
        user.addCredits(addCredits);
        boolean userUpdated = userDto.updateUser(user);
        if (!userUpdated) {
            return "会员信息更新失败";
        }

        Orders order = new Orders();
        order.setId(generateOrderId());
        order.setUserId(user.getId());
        order.setProductName(productName);
        order.setCount(count);
        order.setAmount(totalCost);
        order.setOrderTime(new Date());
        order.setOrderType("购买商品");
        if (!ordersDto.appendOrder(order)) {
            return "交易记录保存失败";
        }

        return "购买成功，消费" + totalCost.toPlainString() + "元，新增积分" + addCredits;
    }

    public List<String> getUserOrderView(String userId) {
        List<Orders> orders = ordersDto.findByUserId(userId);
        List<String> lines = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (Orders order : orders) {
            String line = String.format("编号:%s | 类型:%s | 商品:%s | 数量:%d | 金额:%s | 时间:%s",
                    order.getId(),
                    order.getOrderType(),
                    order.getProductName(),
                    order.getCount() == null ? 0 : order.getCount(),
                    order.getAmount() == null ? "0" : order.getAmount().toPlainString(),
                    order.getOrderTime() == null ? "-" : sdf.format(order.getOrderTime()));
            lines.add(line);
        }
        return lines;
    }

    public boolean hasPurchaseRecord(String userId) {
        for (Orders order : ordersDto.findByUserId(userId)) {
            if ("购买商品".equals(order.getOrderType())) {
                return true;
            }
        }
        return false;
    }

    public boolean appendRechargeOrder(User user, BigDecimal amount) {
        Orders order = new Orders();
        order.setId(generateOrderId());
        order.setUserId(user.getId());
        order.setProductName("余额充值");
        order.setCount(1);
        order.setAmount(amount);
        order.setOrderTime(new Date());
        order.setOrderType("余额充值");
        return ordersDto.appendOrder(order);
    }

    public boolean appendExchangeOrder(User user, BigDecimal amount, int consumeCredits) {
        Orders order = new Orders();
        order.setId(generateOrderId());
        order.setUserId(user.getId());
        order.setProductName("积分兑换");
        order.setCount(consumeCredits);
        order.setAmount(amount);
        order.setOrderTime(new Date());
        order.setOrderType("积分兑换");
        return ordersDto.appendOrder(order);
    }

    private String generateOrderId() {
        long time = System.currentTimeMillis();
        int suffix = random.nextInt(1000);
        return "OD" + time + String.format("%03d", suffix);
    }
}

