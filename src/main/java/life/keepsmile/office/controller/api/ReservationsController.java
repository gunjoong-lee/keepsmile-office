package life.keepsmile.office.controller.api;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

import life.keepsmile.office.bean.Reservations;
import life.keepsmile.office.service.ReservationsService;

@RestController
@RequestMapping("/v2/reservations")
public class ReservationsController {

    @Autowired private ReservationsService service;

    /**
     * 단건 조회
     * GET /v2/reservations/One/{idx}
     */
    @GetMapping("/One/{idx}")
    public Reservations getOne(@PathVariable Integer idx) {
        Reservations dto = new Reservations();
        dto.setIdx(idx);

        List<Reservations> list = service.getList(dto);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 리스트 조회 (Query String 조건 필터링)
     * GET /v2/reservations/List?status=pending
     */
    @GetMapping("/List")
    public List<Reservations> getList(Reservations dto) {
        return service.getList(dto);
    }

    /**
     * 등록
     * POST /v2/reservations
     */
    @PostMapping
    public Reservations insert(@RequestBody Reservations dto) {
        service.regist(dto);
        return dto;
    }

    /**
     * 수정
     * PATCH /v2/reservations/{idx}
     */
    @PatchMapping("/{idx}")
    public int update(@PathVariable Integer idx, @RequestBody Reservations dto) {
        dto.setIdx(idx);
        return service.modify(dto);
    }

    /**
     * 삭제 (Soft delete → delete_fl = 1)
     * DELETE /v2/reservations/{idx}
     */
    @DeleteMapping("/{idx}")
    public int delete(@PathVariable Integer idx) {
        Reservations dto = new Reservations();
        dto.setIdx(idx);
        return service.delete(dto);
    }
}
