package life.keepsmile.office.controller.api;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2")
public class EchoController {

    @GetMapping("/echo")
    public @ResponseBody String getOne() {
        return "ok";
    }

}
