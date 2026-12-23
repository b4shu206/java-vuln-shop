package vnpt.intern.vnptshop.web;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    @Autowired
    JdbcTemplate jdbc;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        HttpSession session, Model model) {
        List<Map<String, Object>> users = jdbc.queryForList(
                "SELECT id, username, full_name FROM users WHERE username = ? AND password = ?",
                username, password);

        if (users.size() == 0) {
            model.addAttribute("error", "Sai tên đăng nhập hoặc mật khẩu");
            model.addAttribute("username", username);
            return "login";
        }

        Map<String, Object> user = users.get(0);
        session.setAttribute("user", user);

        return "redirect:/products";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password,
                           @RequestParam String fullName, @RequestParam String email, Model model) {
        if (username.equals("") || password.length() < 6) {
            model.addAttribute("error", "Tên đăng nhập không được trống, mật khẩu ít nhất 6 ký tự");
            return "register";
        }

        int count = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, username);
        if (count > 0) {
            model.addAttribute("error", "Tên đăng nhập đã có người dùng");
            return "register";
        }

        jdbc.update("INSERT INTO users (username, password, full_name, email) VALUES (?, ?, ?, ?)",
                username, password, fullName, email);
        return "redirect:/login?registered";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/products";
    }
}
