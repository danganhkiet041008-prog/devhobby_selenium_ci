package com.devhobby.selenium.pages;

import com.devhobby.selenium.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

public class CatalogPage extends BasePage {
    // Ô tìm kiếm của trang danh mục: placeholder = catalog.search_placeholder
    private static final By SEARCH_BOX = By.xpath("//input[contains(@placeholder,'Tìm tên hoặc mô tả')]");
    // [ASSUMED] name của các control lọc - chỉnh theo HTML thật
    private static final By CATEGORY   = By.cssSelector("select[name='category'], select[name='categoryId']");
    private static final By MIN_PRICE  = By.cssSelector("input[name='minPrice'], input[name='min']");
    private static final By MAX_PRICE  = By.cssSelector("input[name='maxPrice'], input[name='max']");
    private static final By SORT       = By.cssSelector("select[name='sort']");
    // catalog.filter = "Lọc", catalog.reset = "Đặt lại"
    private static final By BTN_FILTER = By.xpath("//button[normalize-space()='Lọc'] | //input[@type='submit' and @value='Lọc']");
    private static final By BTN_RESET  = By.xpath("//a[normalize-space()='Đặt lại'] | //button[normalize-space()='Đặt lại']");
    // [ASSUMED] thẻ sản phẩm; nếu không khớp, productCount() đếm theo nút "Thêm giỏ"
    private static final By PRODUCT_CARD = By.xpath("//*[@data-testid='product-card'] | //*[contains(@class,'product-card')]");
    private static final By ADD_TO_CART  = By.xpath("//button[contains(normalize-space(),'Thêm giỏ')] | //a[contains(normalize-space(),'Thêm giỏ')]");
    private static final By DETAIL_LINK  = By.xpath("(//a[normalize-space()='Chi tiết'])[1]");
    private static final By EMPTY_MSG    = By.xpath("//*[contains(normalize-space(),'Không tìm thấy sản phẩm phù hợp')]");
    // common.next = "Sau", common.prev = "Trước", "Trang X trên Y"
    private static final By NEXT_PAGE = By.xpath("//a[normalize-space()='Sau']");
    private static final By PREV_PAGE = By.xpath("//a[normalize-space()='Trước']");
    private static final By PAGE_INFO = By.xpath("//*[contains(normalize-space(),'Trang') and contains(normalize-space(),'trên') and not(*[contains(normalize-space(),'trên')])]");

    public CatalogPage(WebDriver driver) { super(driver); }

    public CatalogPage open() {
        open(Config.url("path.catalog"));
        return this;
    }

    public CatalogPage search(String keyword) {
        type(SEARCH_BOX, keyword);
        find(SEARCH_BOX).submit();
        return this;
    }

    public CatalogPage filterByPrice(String min, String max) {
        if (min != null) type(MIN_PRICE, min);
        if (max != null) type(MAX_PRICE, max);
        click(BTN_FILTER);
        return this;
    }

    public CatalogPage sortBy(String visibleText) {
        new Select(find(SORT)).selectByVisibleText(visibleText);
        return this;
    }

    public CatalogPage selectCategoryByIndex(int index) {
        new Select(find(CATEGORY)).selectByIndex(index);
        click(BTN_FILTER);
        return this;
    }

    public CatalogPage reset() {
        click(BTN_RESET);
        return this;
    }

    public int productCount() {
        int cards = findAll(PRODUCT_CARD).size();
        return cards > 0 ? cards : findAll(ADD_TO_CART).size();
    }

    public boolean emptyMessageShown() { return isPresent(EMPTY_MSG); }
    public boolean hasNextPage()       { return isPresent(NEXT_PAGE); }
    public boolean hasPrevPage()       { return isPresent(PREV_PAGE); }

    public String pageInfo() {
        return isPresent(PAGE_INFO) ? find(PAGE_INFO).getText().trim() : "";
    }

    public CatalogPage nextPage() { click(NEXT_PAGE); return this; }
    public CatalogPage prevPage() { click(PREV_PAGE); return this; }

    public CatalogPage addFirstProductToCart() {
        WebElement btn = wait.until(d -> d.findElements(ADD_TO_CART).stream().findFirst().orElse(null));
        btn.click();
        return this;
    }

    public ProductDetailPage openFirstProductDetail() {
        click(DETAIL_LINK);
        return new ProductDetailPage(driver);
    }
}
