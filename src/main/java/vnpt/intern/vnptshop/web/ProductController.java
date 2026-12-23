package vnpt.intern.vnptshop.web;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProductController {

    @Autowired
    JdbcTemplate jdbc;

    @GetMapping("/products")
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "id") String sort,
                       @RequestParam(defaultValue = "asc") String order,
                       Model model) {
        String sql = "SELECT id, name, category, price, stock FROM products WHERE name LIKE '%" + keyword
                + "%' ORDER BY " + sort + " " + order;

        List<Map<String, Object>> products = new ArrayList<>();
        try {
            products = jdbc.queryForList(sql);
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi: " + e.getMessage());
        }

        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("order", order);
        return "products";
    }
}
