package com.vctcn.controller;

import com.vctcn.entity.User;
import com.vctcn.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 登录、退出、首页分发控制器
 */
@Controller
public class LoginController {

    @Autowired
    private UserService userService;

    /**
     * 根路径：已登录按角色进入对应首页，否则进入登录页
     */
    @GetMapping("/")
    public String index(HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/login";
        }
        if (loginUser.getRole() != null && loginUser.getRole() == 1) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/user/home";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "msg", required = false) String msg,
                            @RequestParam(value = "error", required = false) String error,
                            Model model) {
        if (msg != null && !msg.trim().isEmpty()) {
            model.addAttribute("msg", msg);
        } else if (error != null) {
            model.addAttribute("msg", "账号或密码错误，或账号已被禁用");
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {
        User user = userService.login(username, password);
        if (user == null) {
            model.addAttribute("msg", "账号或密码错误，或账号已被禁用");
            model.addAttribute("username", username);
            return "login";
        }
        session.setAttribute("loginUser", user);
        if (user.getRole() != null && user.getRole() == 1) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/user/home";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String confirmPassword,
                             @RequestParam(value = "nickname", required = false) String nickname,
                             HttpSession session,
                             Model model) {
        String account = username == null ? "" : username.trim();
        String pwd = password == null ? "" : password.trim();

        if (account.isEmpty() || pwd.isEmpty()) {
            model.addAttribute("msg", "账号和密码不能为空");
            model.addAttribute("username", account);
            return "register";
        }
        if (!pwd.equals(confirmPassword == null ? "" : confirmPassword.trim())) {
            model.addAttribute("msg", "两次输入的密码不一致");
            model.addAttribute("username", account);
            return "register";
        }
        if (userService.findByUsername(account) != null) {
            model.addAttribute("msg", "该账号已存在，请更换账号或返回登录");
            model.addAttribute("username", account);
            return "register";
        }

        try {
            String displayName = (nickname == null || nickname.trim().isEmpty()) ? account : nickname.trim();
            userService.register(account, pwd, displayName);
        } catch (DuplicateKeyException e) {
            model.addAttribute("msg", "该账号已存在，请更换账号或返回登录");
            model.addAttribute("username", account);
            return "register";
        }

        // 注册成功后自动登录，直接进入用户大厅
        User user = userService.login(account, pwd);
        if (user != null) {
            session.setAttribute("loginUser", user);
        }
        return "redirect:/user/home";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/403")
    public String forbidden() {
        return "error/403";
    }
}
