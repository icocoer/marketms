package top.icocoer.marketms.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.List;
import junit.framework.TestCase;
import top.icocoer.marketms.model.Products;
import top.icocoer.marketms.model.User;

public class MarketSystemFlowTest extends TestCase {

    private final Path userPath = Paths.get("runtime-data", "User.dat");
    private final Path productPath = Paths.get("runtime-data", "Products.dat");
    private final Path orderPath = Paths.get("runtime-data", "Orders.dat");

    @Override
    protected void setUp() throws Exception {
        clearFile(userPath);
        clearFile(productPath);
        clearFile(orderPath);
    }

    public void testRegisterLoginRechargeBuyExchangeFlow() {
        RegisterService registerService = new RegisterService();
        AuthService authService = new AuthService();
        RechargeService rechargeService = new RechargeService();
        OrderService orderService = new OrderService();
        ExchangeService exchangeService = new ExchangeService();
        ProductService productService = new ProductService();

        User user = registerService.registerAndGetUser("张三", "abc_12");
        assertNotNull(user);
        assertEquals(500, user.getCredits().intValue());

        User loginUser = authService.loginUser(user.getId(), "abc_12");
        assertNotNull(loginUser);

        String rechargeResult = rechargeService.recharge(loginUser, new BigDecimal("200"));
        assertTrue(rechargeResult.contains("充值成功"));

        List<Products> products = productService.listProducts();
        assertFalse(products.isEmpty());
        Products selectedProduct = products.get(0);

        String buyResult = orderService.buyProduct(loginUser, selectedProduct.getName(), 1);
        assertTrue(buyResult.contains("购买成功"));

        BigDecimal expectedBalanceAfterBuy = new BigDecimal("200").subtract(selectedProduct.getPrice());
        int expectedCreditsAfterBuy = 500 + selectedProduct.getPrice().multiply(new BigDecimal("10")).intValue();
        assertEquals(expectedBalanceAfterBuy, loginUser.getBalance());
        assertEquals(expectedCreditsAfterBuy, loginUser.getCredits().intValue());

        String exchangeResult = exchangeService.exchange(loginUser, 100);
        assertTrue(exchangeResult.contains("兑换成功"));
        assertEquals(expectedBalanceAfterBuy.add(new BigDecimal("1")), loginUser.getBalance());
        assertEquals(expectedCreditsAfterBuy - 100, loginUser.getCredits().intValue());
    }

    public void testLockAfterThreeFailures() {
        RegisterService registerService = new RegisterService();
        AuthService authService = new AuthService();

        User user = registerService.registerAndGetUser("李四", "abc_34");
        assertNotNull(user);

        assertNull(authService.loginUser(user.getId(), "wrong1"));
        assertEquals(2, authService.getRemainingAttempts(user.getId()));

        assertNull(authService.loginUser(user.getId(), "wrong2"));
        assertEquals(1, authService.getRemainingAttempts(user.getId()));

        assertNull(authService.loginUser(user.getId(), "wrong3"));
        assertTrue(authService.isLocked(user.getId()));
        assertEquals(0, authService.getRemainingAttempts(user.getId()));
    }

    public void testChangePasswordWhenLoggedIn() {
        RegisterService registerService = new RegisterService();
        AuthService authService = new AuthService();

        User user = registerService.registerAndGetUser("王五", "abc_56");
        assertNotNull(user);

        User loginUser = authService.loginUser(user.getId(), "abc_56");
        assertNotNull(loginUser);

        assertTrue(authService.changePassword(loginUser, "new_56"));

        AuthService verifyAuthService = new AuthService();
        assertNull(verifyAuthService.loginUser(user.getId(), "abc_56"));
        assertNotNull(verifyAuthService.loginUser(user.getId(), "new_56"));

        assertFalse(authService.changePassword(null, "abc_78"));
        assertFalse(authService.changePassword(loginUser, "bad"));
    }

    private void clearFile(Path path) throws Exception {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(
                path,
                Collections.emptyList(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE);
    }
}
