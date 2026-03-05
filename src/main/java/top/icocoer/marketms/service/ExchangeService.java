package top.icocoer.marketms.service;

import java.math.BigDecimal;
import top.icocoer.marketms.dto.UserDto;
import top.icocoer.marketms.model.User;

public class ExchangeService {

    private static final int EXCHANGE_RATE_CREDITS = 100;

    private final UserDto userDto = new UserDto();
    private final OrderService orderService = new OrderService();

    public String exchange(User user, int creditsToConsume) {
        if (user == null) {
            return "参数不正确";
        }
        if (creditsToConsume <= 0 || creditsToConsume % EXCHANGE_RATE_CREDITS != 0) {
            return "兑换积分必须是100的整数倍";
        }
        if (!orderService.hasPurchaseRecord(user.getId())) {
            return "请先完成至少一笔购物后再进行积分兑换";
        }

        int userCredits = user.getCredits() == null ? 0 : user.getCredits();
        if (userCredits < creditsToConsume) {
            return "积分不足";
        }

        BigDecimal amount = BigDecimal.valueOf(creditsToConsume / EXCHANGE_RATE_CREDITS);
        user.consumeCredits(creditsToConsume);
        BigDecimal balance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        user.setBalance(balance.add(amount));

        if (!userDto.updateUser(user)) {
            return "兑换失败：会员信息保存失败";
        }
        if (!orderService.appendExchangeOrder(user, amount, creditsToConsume)) {
            return "兑换成功，但交易记录保存失败";
        }
        return "兑换成功，余额增加" + amount.toPlainString() + "元，当前积分：" + user.getCredits();
    }
}
