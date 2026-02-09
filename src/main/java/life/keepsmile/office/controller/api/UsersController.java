package life.keepsmile.office.controller.api;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

import life.keepsmile.office.bean.Users;
import life.keepsmile.office.service.DbService;

@RestController
@RequestMapping("/v2/users")
public class UsersController {

    @Autowired
    private DbService<Users> service;

    /**
     * 단건 조회
     * GET /v2/users/One/{idx}
     */
    @GetMapping("/One/{idx}")
    public Users getOne(@PathVariable Integer idx) {
        Users dto = new Users();
        dto.setIdx(idx);

        List<Users> list = service.getList(dto);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 리스트 조회 (검색 조건 Query String)
     * GET /v2/users/List?user_nm=홍길동
     */
    @GetMapping("/List")
    public List<Users> getList(Users dto) {
        return service.getList(dto);
    }

    /**
     * 등록
     * POST /v2/users
     */
    @PostMapping
    public Users insert(@RequestBody Users dto) {

        // 이름 + 전화번호 모두 일치하는 사용자 조회
        Users param = new Users();
        param.setUser_nm(dto.getUser_nm());
        param.setUser_phone_num(dto.getUser_phone_num());

        List<Users> exist = service.getList(param);

        if (!exist.isEmpty()) {
            // 이미 존재 → 기존 사용자 반환
            return exist.get(0);
        }

        service.regist(dto);
        return dto;
    }
    /**
     * 수정
     * PATCH /v2/users/{idx}
     */
    @PatchMapping("/{idx}")
    public int update(
            @PathVariable Integer idx,
            @RequestBody Users dto
    ) {
        dto.setIdx(idx);
        return service.modify(dto);
    }

    /**
     * 삭제 (Soft Delete)
     * DELETE /v2/users/{idx}
     */
    @DeleteMapping("/{idx}")
    public int delete(@PathVariable Integer idx) {
        Users dto = new Users();
        dto.setIdx(idx);
        return service.delete(dto);
    }
}
