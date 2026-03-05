package top.icocoer.marketms.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import top.icocoer.marketms.dto.ProductsDto;
import top.icocoer.marketms.model.Products;

public class ProductService {

    private final ProductsDto productsDto = new ProductsDto();
    private final Random random = new Random();
    private static final List<String> PRODUCT_NAME_POOL = List.of(
            "牛奶", "面包", "饮料", "饼干", "苹果", "香蕉", "酸奶", "矿泉水", "方便面", "火腿肠");

    public void initializeProductsIfEmpty() {
        ensureDefaultProducts();
    }

    public List<Products> listProducts() {
        ensureDefaultProducts();
        return productsDto.getAllProducts();
    }

    public Products findProduct(String productName) {
        ensureDefaultProducts();
        return productsDto.findByName(productName);
    }

    public boolean consumeStock(String productName, int count) {
        if (productName == null || productName.isBlank() || count <= 0) {
            return false;
        }

        List<Products> products = new ArrayList<>(listProducts());
        for (Products product : products) {
            if (!productName.equals(product.getName())) {
                continue;
            }
            int stock = product.getCount() == null ? 0 : product.getCount();
            if (stock < count) {
                return false;
            }
            product.setCount(stock - count);
            return productsDto.saveAll(products);
        }
        return false;
    }

    private void ensureDefaultProducts() {
        if (!productsDto.getAllProducts().isEmpty()) {
            return;
        }

        List<String> names = new ArrayList<>(PRODUCT_NAME_POOL);
        Collections.shuffle(names, random);

        int productCount = 4 + random.nextInt(3);
        List<Products> defaults = new ArrayList<>();
        for (int i = 0; i < productCount; i++) {
            String name = names.get(i);
            BigDecimal price = BigDecimal.valueOf(5 + random.nextInt(26));
            int stock = 20 + random.nextInt(81);
            defaults.add(new Products(name, price, stock));
        }
        productsDto.saveAll(defaults);
    }
}
