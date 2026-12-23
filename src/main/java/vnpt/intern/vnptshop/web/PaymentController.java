package vnpt.intern.vnptshop.web;

import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.w3c.dom.Document;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class PaymentController {

    @Autowired
    JdbcTemplate jdbc;

    @GetMapping("/payment")
    public String payment(@RequestParam String code, Model model) {
        Map<String, Object> order = jdbc.queryForMap("SELECT * FROM orders WHERE code = ?", code);

        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<payment>\n"
                + "    <orderCode>" + order.get("code") + "</orderCode>\n"
                + "    <amount>" + order.get("total") + "</amount>\n"
                + "    <transactionId>VNPTPAY-" + System.currentTimeMillis() + "</transactionId>\n"
                + "    <status>SUCCESS</status>\n"
                + "</payment>";

        model.addAttribute("order", order);
        model.addAttribute("xml", xml);
        return "payment";
    }

    @PostMapping(value = "/payment/callback", produces = "application/xml")
    @ResponseBody
    public String callback(HttpServletRequest request) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(request.getInputStream());

        String orderCode = doc.getElementsByTagName("orderCode").item(0).getTextContent();
        String status = doc.getElementsByTagName("status").item(0).getTextContent();

        int updated = 0;
        if (status.equals("SUCCESS")) {
            updated = jdbc.update("UPDATE orders SET status = 'PAID' WHERE code = ?", orderCode);
        } else {
            updated = jdbc.update("UPDATE orders SET status = 'FAILED' WHERE code = ?", orderCode);
        }

        if (updated == 0) {
            return "<response><code>01</code><message>Order not found: " + orderCode + "</message></response>";
        }
        return "<response><code>00</code><message>Confirm success: " + orderCode + "</message></response>";
    }
}
