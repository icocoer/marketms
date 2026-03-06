package top.icocoer;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Scanner;
import top.icocoer.marketms.model.Products;
import top.icocoer.marketms.model.User;
import top.icocoer.marketms.service.AuthService;
import top.icocoer.marketms.service.ExchangeService;
import top.icocoer.marketms.service.OrderService;
import top.icocoer.marketms.service.ProductService;
import top.icocoer.marketms.service.RechargeService;
import top.icocoer.marketms.service.RegisterService;

public class App {

    private final RegisterService registerService = new RegisterService();
    private final AuthService authService = new AuthService();
    private final ProductService productService = new ProductService();
    private final OrderService orderService = new OrderService();
    private final ExchangeService exchangeService = new ExchangeService();
    private final RechargeService rechargeService = new RechargeService();
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        new App().start();
    }

    public void start() {
        productService.initializeProductsIfEmpty();
        Scanner scanner = new Scanner(System.in);
        while (true) {
            printMainMenu();
            String cmd = scanner.nextLine().trim();
            switch (cmd) {
                case "1" -> handleRegister(scanner);
                case "2" -> {
                    User user = handleLogin(scanner);
                    if (user != null) {
                        handleUserMenu(scanner, user);
                    }
                }
                case "0" -> {
                    System.out.println("感谢使用，再见！");
                    return;
                }
                default -> System.out.println("输入无效，请重试。");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n====== 会员管理系统 ======");
        System.out.println("1. 开卡注册");
        System.out.println("2. 会员登录");
        System.out.println("0. 退出系统");
        System.out.print("请选择：");
    }

    private void handleRegister(Scanner scanner) {
        System.out.print("请输入姓名（中文2-20个字符）：");
        String name = scanner.nextLine().trim();
        System.out.print("请输入密码（6-8位，字母数字下划线）：");
        String password = scanner.nextLine().trim();

        User user = registerService.registerAndGetUser(name, password);
        if (user == null) {
            System.out.println("开卡失败，请检查姓名或密码格式。");
            return;
        }

        System.out.println("开卡成功！");
        System.out.println("卡号：" + user.getId());
        System.out.println("初始积分：" + user.getCredits());
        System.out.println("注册时间：" + sdf.format(user.getRegisterTime()));
    }

    private User handleLogin(Scanner scanner) {
        System.out.print("请输入卡号：");
        String cardId = scanner.nextLine().trim();
        if (authService.isLocked(cardId)) {
            System.out.println("该账号已锁定，请联系管理员。");
            return null;
        }

        System.out.print("请输入密码：");
        String password = scanner.nextLine().trim();

        User user = authService.loginUser(cardId, password);
        if (user == null) {
            int remaining = authService.getRemainingAttempts(cardId);
            if (remaining == 0) {
                System.out.println("登录失败次数达到3次，账号已锁定。");
            } else {
                System.out.println("登录失败，剩余尝试次数：" + remaining);
            }
            return null;
        }

        System.out.println("登录成功，欢迎您：" + user.getName());
        return user;
    }

    private void handleUserMenu(Scanner scanner, User user) {
        while (true) {
            printUserMenu(user);
            String cmd = scanner.nextLine().trim();
            switch (cmd) {
                case "1" -> handleBuy(scanner, user);
                case "2" -> handleOrderList(user);
                case "3" -> handleExchange(scanner, user);
                case "4" -> handleRecharge(scanner, user);
                case "5" -> handleChangePassword(scanner, user);
                case "0" -> {
                    System.out.println("已退出登录。");
                    return;
                }
                default -> System.out.println("输入无效，请重试。");
            }
        }
    }

    private void printUserMenu(User user) {
        System.out.println("\n====== 会员功能菜单 ======");
        System.out.println("当前卡号：" + user.getId());
        System.out.println("当前余额：" + (user.getBalance() == null ? "0" : user.getBalance().toPlainString()) + " 元");
        System.out.println("当前积分：" + (user.getCredits() == null ? 0 : user.getCredits()));
        System.out.println("1. 购买商品");
        System.out.println("2. 查询交易记录");
        System.out.println("3. 积分兑换余额");
        System.out.println("4. 余额充值");
        System.out.println("5. 修改登录密码");
        System.out.println("0. 退出登录");
        System.out.print("请选择：");
    }

    private void handleBuy(Scanner scanner, User user) {
        List<Products> products = productService.listProducts();
        if (products.isEmpty()) {
            System.out.println("暂无可售商品。");
            return;
        }

        System.out.println("--- 商品列表 ---");
        for (int i = 0; i < products.size(); i++) {
            Products product = products.get(i);
            System.out.println((i + 1) + ". 名称:" + product.getName()
                    + " | 单价:" + product.getPrice().toPlainString()
                    + " | 库存:" + product.getCount());
        }

        System.out.print("请输入商品名称或编号：");
        String input = scanner.nextLine().trim();

        String name;
        if (input.matches("\\d+")) {
            int index;
            try {
                index = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("商品编号格式不正确。");
                return;
            }

            if (index < 1 || index > products.size()) {
                System.out.println("商品编号不存在。");
                return;
            }
            name = products.get(index - 1).getName();
        } else {
            name = input;
        }

        System.out.print("请输入购买数量：");
        String countText = scanner.nextLine().trim();

        int count;
        try {
            count = Integer.parseInt(countText);
        } catch (NumberFormatException e) {
            System.out.println("数量必须为整数。");
            return;
        }

        String result = orderService.buyProduct(user, name, count);
        System.out.println(result);
    }

    private void handleOrderList(User user) {
        List<String> lines = orderService.getUserOrderView(user.getId());
        if (lines.isEmpty()) {
            System.out.println("暂无交易记录。");
            return;
        }

        System.out.println("--- 交易记录 ---");
        for (String line : lines) {
            System.out.println(line);
        }
    }

    private void handleExchange(Scanner scanner, User user) {
        System.out.print("请输入要兑换的积分（100的倍数）：");
        String creditText = scanner.nextLine().trim();
        int credits;
        try {
            credits = Integer.parseInt(creditText);
        } catch (NumberFormatException e) {
            System.out.println("积分必须为整数。");
            return;
        }

        String result = exchangeService.exchange(user, credits);
        System.out.println(result);
    }

    private void handleRecharge(Scanner scanner, User user) {
        System.out.print("请输入充值金额（100的倍数）：");
        String moneyText = scanner.nextLine().trim();
        BigDecimal amount;
        try {
            amount = new BigDecimal(moneyText);
        } catch (NumberFormatException e) {
            System.out.println("金额格式不正确。");
            return;
        }

        String result = rechargeService.recharge(user, amount);
        System.out.println(result);
    }

    private void handleChangePassword(Scanner scanner, User user) {
        System.out.print("请输入新密码（6-8位，字母数字下划线）：");
        String newPassword = scanner.nextLine().trim();
        System.out.print("请再次输入新密码：");
        String confirmPassword = scanner.nextLine().trim();

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("两次输入密码不一致。");
            return;
        }

        boolean changed = authService.changePassword(user, newPassword);
        if (changed) {
            System.out.println("密码修改成功，请使用新密码登录。");
        } else {
            System.out.println("密码修改失败，请确认已登录且密码格式正确。");
        }
    }
}
