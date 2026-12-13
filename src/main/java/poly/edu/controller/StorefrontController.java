package poly.edu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import poly.edu.entity.Product;
import poly.edu.repository.ProductRepository;
import poly.edu.repository.StaffRepository;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class StorefrontController {

        private final ProductRepository productRepository;
        private final StaffRepository staffRepository;

        @GetMapping("/")
        public String home(Model model) {
                Page<Product> featuredPage = productRepository
                        .findByActiveTrue(PageRequest.of(0, 6,
                                Sort.sort(Product.class).by(Product::getId).descending()));
                model.addAttribute("featuredProducts", featuredPage.getContent());
                model.addAttribute("viewName", "home/index");
                return "layout/main";
        }

        @GetMapping("/catalog")
        public String catalog(
                @RequestParam(name = "keyword", required = false) String keyword,
                @RequestParam(name = "categoryId", required = false) String categoryId,
                @RequestParam(name = "minPrice", required = false) Double minPrice,
                @RequestParam(name = "maxPrice", required = false) Double maxPrice,
                @RequestParam(name = "sort", defaultValue = "id,asc") String sort,
                @RequestParam(name = "page", defaultValue = "0") int page,
                Model model) {
                String[] sortParts = sort.split(",");
                String sortField = switch (sortParts[0]) {
                        case "name" -> "name";
                        case "price" -> "price";
                        default -> "id";
                };
                Sort.Direction direction = (sortParts.length > 1 && "desc".equalsIgnoreCase(sortParts[1]))
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

                Pageable pageable = PageRequest.of(Math.max(0, page), 6, Sort.by(direction, sortField));
                Page<Product> productPage = productRepository.searchAdvanced(
                        keyword != null ? keyword.trim() : null,
                        categoryId != null ? categoryId.trim() : null,
                        minPrice,
                        maxPrice,
                        true,
                        pageable);

                model.addAttribute("productPage", productPage);
                model.addAttribute("keyword", keyword);
                model.addAttribute("categoryId", categoryId);
                model.addAttribute("minPrice", minPrice);
                model.addAttribute("maxPrice", maxPrice);
                model.addAttribute("sort", sort);
                model.addAttribute("viewName", "consultation/catalog");
                return "layout/main";
        }

        @GetMapping("/product/{id}")
        public String productDetail(@PathVariable("id") Integer id, Model model) {
                Product product = productRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm ID: " + id));
                List<Product> related = productRepository
                        .findByCategory_Id(product.getCategory().getId(), PageRequest.of(0, 4))
                        .getContent()
                        .stream()
                        .filter(p -> !p.getId().equals(product.getId()))
                        .toList();

                model.addAttribute("product", product);
                model.addAttribute("relatedProducts", related);
                model.addAttribute("staffs", staffRepository.findByActiveTrue());
                model.addAttribute("viewName", "consultation/detail");
                return "layout/main";
        }
}