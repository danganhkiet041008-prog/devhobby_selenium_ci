package com.devhobby.selenium.tests;

import com.devhobby.selenium.core.BaseTest;
import com.devhobby.selenium.pages.CatalogPage;
import com.devhobby.selenium.pages.ProductDetailPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class CatalogTest extends BaseTest {
    /** Theo catalog.subtitle: phân trang 6 sản phẩm/trang. */
    private static final int PAGE_SIZE = 6;
    private static final String NO_MATCH = "zzzxxxkhongtontai123";

    @Test(groups = {"smoke"}, description = "TC_CAT_01 - Danh mục hiển thị tối đa 6 sản phẩm/trang")
    public void catalogShowsProductsWithPageSizeLimit() {
        CatalogPage catalog = new CatalogPage(driver()).open();
        int n = catalog.productCount();
        Assert.assertTrue(n > 0, "Danh mục không có sản phẩm (kiểm tra dữ liệu mẫu trong SQL Server)");
        Assert.assertTrue(n <= PAGE_SIZE, "Một trang hiển thị " + n + " sản phẩm, vượt quá " + PAGE_SIZE);
    }

    @Test(groups = {"regression"}, description = "TC_CAT_02 - Tìm từ khóa không tồn tại hiển thị thông báo rỗng")
    public void searchWithNoMatchShowsEmptyMessage() {
        CatalogPage catalog = new CatalogPage(driver()).open().search(NO_MATCH);
        Assert.assertTrue(catalog.emptyMessageShown(), "Không hiện thông báo 'Không tìm thấy sản phẩm phù hợp'");
        Assert.assertEquals(catalog.productCount(), 0, "Vẫn còn sản phẩm dù từ khóa không khớp");
    }

    @Test(groups = {"regression"}, description = "TC_CAT_03 - Tìm từ khóa hợp lệ trả về kết quả")
    public void searchWithValidKeywordReturnsResults() {
        CatalogPage catalog = new CatalogPage(driver()).open().search("Gundam");
        Assert.assertFalse(catalog.emptyMessageShown(), "Từ khóa 'Gundam' không trả về kết quả");
        Assert.assertTrue(catalog.productCount() > 0);
    }

    @Test(groups = {"regression"}, description = "TC_CAT_04 - Lọc theo khoảng giá không có sản phẩm (giá biên)")
    public void priceFilterOutOfRangeShowsEmpty() {
        CatalogPage catalog = new CatalogPage(driver()).open().filterByPrice("999999999", "1000000000");
        Assert.assertTrue(catalog.emptyMessageShown(), "Khoảng giá cực lớn phải không có sản phẩm");
    }

    @Test(groups = {"regression"}, description = "TC_CAT_05 - Nút Đặt lại khôi phục danh sách ban đầu")
    public void resetRestoresFullList() {
        CatalogPage catalog = new CatalogPage(driver()).open();
        int before = catalog.productCount();
        catalog.search(NO_MATCH);
        Assert.assertEquals(catalog.productCount(), 0);
        catalog.reset();
        Assert.assertEquals(catalog.productCount(), before, "Sau 'Đặt lại' số sản phẩm phải như ban đầu");
    }

    @Test(groups = {"regression"}, description = "TC_CAT_06 - Phân trang: Sau/Trước đổi trang")
    public void paginationNextAndPrevious() {
        CatalogPage catalog = new CatalogPage(driver()).open();
        if (!catalog.hasNextPage()) {
            throw new SkipException("Dữ liệu chỉ có 1 trang (<= 6 sản phẩm), bỏ qua test phân trang");
        }
        String page1 = catalog.pageInfo();
        catalog.nextPage();
        Assert.assertNotEquals(catalog.pageInfo(), page1, "Thông tin trang không đổi sau khi bấm 'Sau'");
        Assert.assertTrue(catalog.hasPrevPage(), "Trang 2 phải có nút 'Trước'");
        catalog.prevPage();
        Assert.assertEquals(catalog.pageInfo(), page1, "Quay lại trang 1 không đúng");
    }

    @Test(groups = {"regression"}, description = "TC_CAT_07 - Xem chi tiết sản phẩm")
    public void openProductDetail() {
        CatalogPage catalog = new CatalogPage(driver()).open();
        ProductDetailPage detail = catalog.openFirstProductDetail();
        Assert.assertFalse(detail.productName().isEmpty(), "Trang chi tiết không có tên sản phẩm");
        Assert.assertTrue(detail.stockInfoShown(), "Thiếu thông tin tồn kho");
        Assert.assertTrue(detail.categoryShown(), "Thiếu danh mục");
    }
}
