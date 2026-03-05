package top.icocoer.marketms.service;

import java.math.BigDecimal;
import top.icocoer.marketms.dto.UserDto;
import top.icocoer.marketms.model.User;

public class RechargeService {

    private final UserDto userDto = new UserDto();
    private final OrderService orderService = new OrderService();

    public String recharge(User user, BigDecimal amount) {
        if (user == null || amount == null) {
            return "参数不正确";
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return "充值金额必须为正整数";
        }
        if (amount.remainder(new BigDecimal("100")).compareTo(BigDecimal.ZERO) != 0) {
            return "充值金额必须是100的整数倍";
        }

        BigDecimal balance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        user.setBalance(balance.add(amount));
        if (!userDto.updateUser(user)) {
            return "充值失败：会员信息保存失败";
        }
        if (!orderService.appendRechargeOrder(user, amount)) {
            return "充值成功，但交易记录保存失败";
        }
        return "充值成功，当前余额：" + user.getBalance().toPlainString() + "元";
    }
}

