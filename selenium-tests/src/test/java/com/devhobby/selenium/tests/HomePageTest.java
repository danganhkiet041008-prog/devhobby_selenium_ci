package com.devhobby.selenium.tests;

import com.devhobby.selenium.core.BaseTest;
import com.devhobby.selenium.pages.CatalogPage;
import com.devhobby.selenium.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HomePageTest extends BaseTest {

    @Test(groups = {"smoke"}, description = "TC_HOME_01 - Trang chủ hiển thị banner và thanh điều hướng")
    public void homePageLoadsWithHeroAndNavbar() {
        HomePage home = new HomePage(driver()).open();
        Assert.assertTrue(home.heroVisible(), "Không thấy tiêu đề hero của trang chủ");
        Assert.assertTrue(home.navbarIsComplete(), "Thanh điều hướng thiếu Trang chủ/Sản phẩm/Giỏ hàng");
        Assert.assertTrue(home.title().toUpperCase().contains("DEVHOBBY") || home.brandVisible(),
                "Không thấy thương hiệu DEVHOBBY");
    }

    @Test(groups = {"regression"}, description = "TC_HOME_02 - Hiển thị sản phẩm nổi bật và khối cam kết")
    public void homePageShowsFeaturedAndCommitments() {
        HomePage home = new HomePage(driver()).open();
        Assert.assertTrue(home.featuredVisible(), "Thiếu mục 'Sản phẩm nổi bật'");
        Assert.assertTrue(home.commitmentsVisible(), "Thiếu khối cam kết dịch vụ");
    }

    @Test(groups = {"smoke"}, description = "TC_HOME_03 - Điều hướng từ trang chủ sang danh mục sản phẩm")
    public void navigateToCatalogFromNavbar() {
        HomePage home = new HomePage(driver()).open();
        CatalogPage catalog = home.goToCatalogViaNav();
        Assert.assertTrue(catalog.pageContainsText("Danh mục sản phẩm"), "Không vào được trang danh mục");
    }
}
