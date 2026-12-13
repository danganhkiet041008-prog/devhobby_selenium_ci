package com.devhobby.selenium.tests;

import com.devhobby.selenium.core.BaseTest;
import com.devhobby.selenium.pages.CatalogPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CartTest extends BaseTest {

    @Test(groups = {"smoke"}, description = "TC_CART_01 - Giỏ hàng phiên mới hiển thị thông báo trống")
    public void newSessionCartIsEmpty() {
        CartPage cart = new CartPage(driver()).open();
        Assert.assertTrue(cart.isEmpty(), "Giỏ hàng của phiên mới phải trống");
    }

    @Test(groups = {"smoke"}, description = "TC_CART_02 - Thêm sản phẩm vào giỏ")
    public void addProductToCart() {
        new CatalogPage(driver()).open().addFirstProductToCart();
        CartPage cart = new CartPage(driver()).open();
        Assert.assertFalse(cart.isEmpty(), "Đã thêm sản phẩm nhưng giỏ vẫn trống");
        Assert.assertTrue(cart.totalShown(), "Không thấy dòng tổng tiền tạm tính");
        Assert.assertTrue(cart.checkoutAvailable(), "Không thấy nút 'Tiến hành đặt mua'");
    }

    @Test(groups = {"regression"}, description = "TC_CART_03 - Xóa toàn bộ giỏ hàng")
    public void clearCartEmptiesIt() {
        new CatalogPage(driver()).open().addFirstProductToCart();
        CartPage cart = new CartPage(driver()).open();
        Assert.assertFalse(cart.isEmpty());
        cart.clearCart();
        Assert.assertTrue(cart.waitUntilEmpty(), "Sau khi xóa toàn bộ, giỏ phải hiện thông báo trống");
    }
}
