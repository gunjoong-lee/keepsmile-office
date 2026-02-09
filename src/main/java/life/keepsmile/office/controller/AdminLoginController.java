package life.keepsmile.office.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Slf4j
@Controller
public class AdminLoginController {

    // 로그인 페이지
    @GetMapping("/login")
    public String loginPage() {
        return "login/login";
    }

    // 로그인 처리
    @PostMapping("/login")
    public String loginProcess(HttpServletRequest request,
                               String username,
                               String password,
                               Model model) {
    	
    	log.info("usernamd : {} password : {}",username,password);
    	
        // 하드코딩 계정 검증
        if ("admin".equals(username) && "keepsmile77!".equals(password)) {

            HttpSession session = request.getSession(true);
            session.setAttribute("users", username);

            log.info("session : {}",session);
            
            return "redirect:/home";
        }

        model.addAttribute("error", "아이디 또는 비밀번호가 올바르지 않습니다.");
        return "login/login";
    }

    // 로그아웃
    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return "redirect:/login";
    }
}
