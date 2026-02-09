package life.keepsmile.office.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
public class AdminHomeController {

    @GetMapping({"/","/home"})
    public String homeMain() {
    	
    	log.info("home");
    	
        return "home/home-main";
    }
}
