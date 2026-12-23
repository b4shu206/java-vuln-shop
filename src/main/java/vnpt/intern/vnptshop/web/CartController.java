package vnpt.intern.vnptshop.web;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class CartController {

    @Autowired
    JdbcTemplate jdbc;

    @GetMapping("/cart")
    public String view(@CookieValue(name = "CART", required = false) String cookie, Model model) throws Exception {
        HashMap<Integer, Integer> cart = readCart(cookie);

        List<Map<String, Object>> lines = new ArrayList<>();
        int total = 0;
        for (Integer productId : cart.keySet()) {
            int quantity = cart.get(productId);
            Map<String, Object> product = jdbc.queryForMap("SELECT name, price FROM products WHERE id = ?", productId);
            int price = (int) product.get("price");

            Map<String, Object> line = new HashMap<>();
            line.put("name", product.get("name"));
            line.put("price", price);
            line.put("quantity", quantity);
            line.put("lineTotal", price * quantity);
            lines.add(line);

            total = total + price * quantity;
        }

        model.addAttribute("lines", lines);
        model.addAttribute("total", total);
        return "cart";
    }

    @PostMapping("/cart/add")
    public String add(@CookieValue(name = "CART", required = false) String cookie,
                      @RequestParam int productId, @RequestParam(defaultValue = "1") int quantity,
                      HttpServletResponse response) throws Exception {
        HashMap<Integer, Integer> cart = readCart(cookie);

        if (cart.containsKey(productId)) {
            cart.put(productId, cart.get(productId) + quantity);
        } else {
            cart.put(productId, quantity);
        }

        saveCart(cart, response);
        return "redirect:/cart";
    }

    @PostMapping("/cart/checkout")
    public String checkout(@CookieValue(name = "CART", required = false) String cookie,
                           HttpSession session, HttpServletResponse response) throws Exception {
        Map user = (Map) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        HashMap<Integer, Integer> cart = readCart(cookie);
        if (cart.size() == 0) {
            return "redirect:/cart";
        }

        int total = 0;
        for (Integer productId : cart.keySet()) {
            int quantity = cart.get(productId);
            int price = jdbc.queryForObject("SELECT price FROM products WHERE id = ?", Integer.class, productId);
            total = total + price * quantity;
        }

        String code = "DH" + System.currentTimeMillis();
        jdbc.update("INSERT INTO orders (code, username, total, status) VALUES (?, ?, ?, 'PENDING')",
                code, user.get("username"), total);

        saveCart(new HashMap<>(), response);
        return "redirect:/payment?code=" + code;
    }

    @PostMapping("/cart/clear")
    public String clear(HttpServletResponse response) throws Exception {
        saveCart(new HashMap<>(), response);
        return "redirect:/cart";
    }

    HashMap<Integer, Integer> readCart(String cookie) throws Exception {
        if (cookie == null || cookie.equals("")) {
            return new HashMap<>();
        }

        byte[] data = Base64.getDecoder().decode(cookie);
        ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data));
            HashMap<Integer, Integer> cart = (HashMap<Integer, Integer>) in.readObject();
        in.close();
        return cart;
    }

    void saveCart(HashMap<Integer, Integer> cart, HttpServletResponse response) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ObjectOutputStream out = new ObjectOutputStream(bytes);
        out.writeObject(cart);
        out.close();

        String value = Base64.getEncoder().encodeToString(bytes.toByteArray());
        Cookie cookie = new Cookie("CART", value);
        cookie.setPath("/");
        response.addCookie(cookie);
    }
}
