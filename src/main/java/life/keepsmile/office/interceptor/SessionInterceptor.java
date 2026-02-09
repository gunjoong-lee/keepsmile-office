package life.keepsmile.office.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class SessionInterceptor implements HandlerInterceptor {

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
	        throws Exception {

	    String uri = request.getRequestURI();

	    // 에러 페이지는 통과
	    if (uri.contains("error")) return true;

	    HttpSession session = request.getSession(false);

	    if (session == null) {
	        response.sendRedirect(request.getContextPath() + "/login");
	        return false;
	    }

	    // 🔥 로그인 체크 — users 키로 변경
	    Object loginUser = session.getAttribute("users");

	    if (loginUser != null) {
	        log.info("### session active -> {}", loginUser);
	        return true;
	    }

	    response.sendRedirect(request.getContextPath() + "/login");
	    return false;
	}


    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) {}

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {}
}
