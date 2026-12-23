package vnpt.intern.vnptshop.web;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import freemarker.template.Configuration;
import freemarker.template.Template;
import jakarta.servlet.http.HttpSession;

@Controller
public class InvoiceController {

    @Autowired
    JdbcTemplate jdbc;

    @GetMapping("/invoice")
    public String invoice(@RequestParam String code, HttpSession session, Model model) throws Exception {
        Map user = (Map) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Map<String, Object> order = jdbc.queryForMap("SELECT * FROM orders WHERE code = ?", code);
        if (!order.get("username").equals(user.get("username")) || !order.get("status").equals("PAID")) {
            return "redirect:/products";
        }

        String fullName = (String) user.get("full_name");

        String text = "Khách hàng: " + fullName + "\n"
                + "Mã đơn hàng: ${order.code}\n"
                + "Số tiền: ${order.total} đ\n"
                + "Cảm ơn quý khách đã mua hàng tại VNPT Shop!";

        Map<String, Object> data = new HashMap<>();
        data.put("order", order);

        Configuration cfg = new Configuration(Configuration.VERSION_2_3_32);
        Template template = new Template("invoice", new StringReader(text), cfg);
        StringWriter result = new StringWriter();
        template.process(data, result);

        model.addAttribute("invoice", result.toString());
        return "invoice";
    }
}
