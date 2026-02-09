package life.keepsmile.office.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import life.keepsmile.office.bean.Users;
import life.keepsmile.office.service.DbService;

@Controller
@RequestMapping("/admin")
public class AdminUsersController {

    @Autowired
    private DbService<Users> usersService;

    /** 목록 */
    @GetMapping("/users")
    public String list(Model model, @ModelAttribute("params") Users params) {

        List<Users> usersList = usersService.getList(params);

        model.addAttribute("usersList", usersList);
        return "users/users-list";
    }

    /** 등록 페이지 */
    @GetMapping("/users-create")
    public String createForm() {
        return "users/users-create";
    }

    /** 등록 처리 */
    @PostMapping("/users-create")
    public String create(@ModelAttribute Users user) {

        usersService.regist(user);
        return "redirect:/admin/users";
    }

    /** 수정 페이지 */
    @GetMapping("/users-edit/{idx}")
    public String editForm(@PathVariable Integer idx, Model model) {

        Users params = new Users();
        params.setIdx(idx);

        List<Users> usersList = usersService.getList(params);

        if (usersList.isEmpty()) {
            return "redirect:/admin/users";
        }

        model.addAttribute("user", usersList.get(0));

        return "users/users-edit";
    }

    /** 수정 처리 */
    @PostMapping("/users-edit/{idx}")
    public String edit(@PathVariable Integer idx, @ModelAttribute Users user) {

        user.setIdx(idx);
        usersService.modify(user);

        return "redirect:/admin/users";
    }

    /** 삭제 처리 (soft delete) */
    @PostMapping("/users-delete/{idx}")
    public String delete(@PathVariable Integer idx) {

        Users params = new Users();
        params.setIdx(idx);

        usersService.delete(params);
        return "redirect:/admin/users";
    }
}
