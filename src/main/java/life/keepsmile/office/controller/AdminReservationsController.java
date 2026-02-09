package life.keepsmile.office.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.slack.api.model.Attachment;
import com.slack.api.model.Field;

import life.keepsmile.office.bean.ReservationHistoryRow;
import life.keepsmile.office.bean.Reservations;
import life.keepsmile.office.bean.SlackChannelId;
import life.keepsmile.office.bean.Users;
import life.keepsmile.office.service.DbService;
import life.keepsmile.office.service.ReservationsService;
import life.keepsmile.office.service.SlackService;
import life.keepsmile.office.utils.Utils;

@Controller
@RequestMapping("/admin")
public class AdminReservationsController {

    @Autowired private ReservationsService reservationsService;
    @Autowired private DbService<Users> usersService;
	@Autowired private SlackService slackService;

    /** 목록 */
    @GetMapping("/reservations")
    public String list(Model model, @ModelAttribute("params") Reservations params) {

        List<Reservations> reservationsList = reservationsService.getList(params);

        model.addAttribute("reservationsList", reservationsList);
        return "reservations/reservations-list";
    }

    /** 등록 페이지 */
    @GetMapping("/reservations-create")
    public String createForm() {
        return "reservations/reservations-create";
    }

    /** 등록 처리 */
    @PostMapping("/reservations-create")
    public String create(@ModelAttribute Reservations requestReservations) {
    	
    	
        setUserIdx(requestReservations);
        
        int rstCnt = reservationsService.registWithAmbulanceReview(requestReservations);
        
        if(rstCnt == 1) {
        	slackService.sendMessage(SlackChannelId.RESERVATION.getId(), bodyMakerUserWithSlack(requestReservations,"등록"));
        }
        
        return "redirect:/admin/reservations";
    }

	private void setUserIdx(Reservations requestReservations) {
		String user_nm = requestReservations.getPatient_name();
        String user_phone_num = requestReservations.getPatient_phone_number();

        Users users = new Users();
        users.setUser_nm(user_nm);
        users.setUser_phone_num(user_phone_num);
        List<Users> usersList = usersService.getList(users);
        
        Users targetUser;

        if (usersList != null && !usersList.isEmpty()) {
            targetUser = usersList.get(0);
        } else {
            usersService.regist(users);
            targetUser = users;
        }

        requestReservations.setUser_idx(targetUser.getIdx());
	}

    /** 수정 페이지 */
	@GetMapping("/reservations-edit/{idx}")
	public String editForm(@PathVariable Integer idx, Model model) {

	    Reservations params = new Reservations();
	    params.setIdx(idx);

	    List<Reservations> reservationsList = reservationsService.getList(params);
	    if (reservationsList.isEmpty()) {
	        return "redirect:/admin/reservations";
	    }

	    Reservations reservation = reservationsList.get(0);
	    model.addAttribute("reservation", reservation);

	    // ✅ 최신 리뷰 1개 조회해서 모델에 넣기
	    String latest = reservationsService.getLatestAmbulanceReviewText(
	        reservation.getAmbulance_company_idx(), // 업체 idx
	        reservation.getIdx()                    // 예약 idx
	    );
	    model.addAttribute("ambulance_review_latest", latest);

	    return "reservations/reservations-edit";
	}


    /** 수정 처리 */
    @PostMapping("/reservations-edit/{idx}")
    public String edit(@PathVariable Integer idx, @ModelAttribute Reservations requestReservations) {

    	requestReservations.setIdx(idx);
        
        setUserIdx(requestReservations);
        
        int rstCnt = reservationsService.modifyWithAmbulanceReview(requestReservations);
        
        if(rstCnt == 1) {
        	slackService.sendMessage(SlackChannelId.RESERVATION.getId(), bodyMakerUserWithSlack(requestReservations,"수정"));
        }

        return "redirect:/admin/reservations";
    }

    /** 삭제 처리 (Soft Delete) */
    @PostMapping("/reservations-delete/{idx}")
    public String delete(@PathVariable Integer idx) {

        Reservations params = new Reservations();
        params.setIdx(idx);

        reservationsService.delete(params);
        return "redirect:/admin/reservations";
    }
    /**
     * 예약자 noti 정보를 만든다
     * @param reservations
     * @return
     */
    private List<Attachment> bodyMakerUserWithSlack(Reservations r, String title) {

        Attachment a = new Attachment();
        a.setColor("#1b56fa");
        a.setPretext("킵스마일 예약 " + title);
        a.setTitle("예약 상세 정보");
        a.setFooter("킵스마일 알리미");
        a.setFooterIcon("https://keepsmile.life/favicon.ico");
        a.setTs(String.valueOf(Utils.getNowUnixTime()));

        // ⭐ mrkdwn 활성화 (사용 중인 라이브러리에 따라 메서드/필드명이 다를 수 있음)
        // a.setMrkdwnIn(Arrays.asList("text"));  // 지원하면 넣어주세요

        a.setText(buildSlackText(r, title)); // <-- 여기서 "제목 : 내용" 형태로 구성
        // fields는 비워도 됨
        a.setFields(new ArrayList<>());

        return List.of(a);
    }
    @GetMapping("/reservations/history")
    @ResponseBody
    public List<ReservationHistoryRow> reservationHistory(
            @RequestParam("patient_name") String patientName,
            @RequestParam("patient_phone_number") String patientPhoneNumber
    ) {
        String name = patientName == null ? "" : patientName.trim();
        String phone = patientPhoneNumber == null ? "" : patientPhoneNumber.trim();
        if (name.isEmpty() || phone.isEmpty()) return Collections.emptyList();

        return reservationsService.getHistoryByPatient(name, phone, 10);
    }

    private String buildSlackText(Reservations r, String title) {
        StringBuilder sb = new StringBuilder();

        sb.append("*신규 예약이 ").append(title).append("되었습니다.*\n\n");

        sb.append("*기본 정보*\n");
        sb.append(kv("예약번호", String.valueOf(r.getIdx()))).append('\n');
        sb.append(kv("출발 시각", nvl(r.getDeparture_datetime()))).append('\n');
        sb.append(kv("차량 종류", carKindLabel(r.getCar_kind()))).append('\n');
        sb.append(kv("야간 여부", (r.getIs_night() != null && r.getIs_night() == 1) ? "야간" : "주간")).append('\n');
        sb.append('\n');

        sb.append("*출발지*\n");
        sb.append(kv("주소", joinAddr(r.getDeparture_detail_address(), r.getDeparture_detail_address2()))).append('\n');
        sb.append(kv("엘리베이터", "yes".equals(r.getDeparture_elevator()) ? "있음" : "없음")).append('\n');
        sb.append('\n');

        sb.append("*도착지*\n");
        sb.append(kv("주소", joinAddr(r.getDestination_detail_address(), r.getDestination_detail_address2()))).append('\n');
        sb.append(kv("엘리베이터", "yes".equals(r.getDestination_elevator()) ? "있음" : "없음")).append('\n');
        sb.append(kv("보호자 탑승", r.getGuardian_boarding() == null ? "미입력" : r.getGuardian_boarding() + "명")).append('\n');

        // 병원 방문 목적 추가(원하시는 항목)
        sb.append(kv("병원 방문 목적", visitPurposeLabel(r.getVisit_purpose()))).append('\n');

        sb.append(kv("환자 정보",
                String.format("성별 %s / 나이 %s세 / 키 %scm / 몸무게 %skg",
                        nvl(r.getPatient_gender()),
                        nvl(r.getPatient_age()),
                        nvl(r.getPatient_height()),
                        nvl(r.getPatient_weight())
                ))).append('\n');
        sb.append('\n');

        sb.append("*의료 옵션*\n");
        sb.append(kv("옵션",
                String.format("산소 %s / 소변줄 %s / 등에 매기 %s / 수액 %s",
                        yn(r.getOxygen_support()),
                        yn(r.getSedation()),
                        yn(r.getBack_carry()),
                        yn(r.getInfusion())
                ))).append('\n');
        sb.append('\n');

        sb.append("*요금*\n");
        sb.append(kv("예상 거리/시간",
                String.format("%skm / %s분", nvl(r.getPredicted_distance()), nvl(r.getPredicted_duration()))
        )).append('\n');
        sb.append(kv("예상 요금",
                r.getPredicted_fee() == null ? "미산정" : String.format("%,d원", r.getPredicted_fee())
        )).append('\n');
        sb.append('\n');

        sb.append("*기타*\n");
        sb.append(kv("환자명", nvl(r.getPatient_name()))).append('\n');
        sb.append(kv("환자 연락처", nvl(r.getPatient_phone_number()))).append('\n');
        sb.append(kv("증상 및 상태", nvl(r.getDescription()))).append('\n');
        sb.append(kv("상병 코드", nvl(r.getPatient_relation()))).append('\n');
        sb.append(kv("메모", nvl(r.getMemo())));

        return sb.toString();
    }

    private String carKindLabel(String kind) {
        if (kind == null) return "미입력";
        return switch (kind.trim().toLowerCase()) {
            case "special" -> "특수";
            case "normal"  -> "일반";
            default        -> kind; // 혹시 다른 값이면 원본 그대로
        };
    }
    
    /** Slack mrkdwn: *라벨:* 값 */
    private String kv(String label, String value) {
        return String.format("*%s:* %s", label, value == null ? "" : value);
    }

    private String joinAddr(String a1, String a2) {
        String s1 = nvl(a1).trim();
        String s2 = nvl(a2).trim();
        if (s1.isEmpty()) return s2;
        if (s2.isEmpty()) return s1;
        return s1 + " " + s2;
    }

    private String visitPurposeLabel(Integer v) {
        if (v == null) return "미입력";
        return switch (v) {
            case 0 -> "외래";
            case 1 -> "입원";
            case 2 -> "응급실";
            default -> "기타(" + v + ")";
        };
    }


	private Field field(String title, String value) {
	    Field f = new Field();
	    f.setTitle(title);
	    f.setValue(value == null || value.isEmpty() ? "미입력" : value);
	    f.setValueShortEnough(false);
	    return f;
	}

	private String nvl(Object o) {
	    return o == null ? "미입력" : String.valueOf(o);
	}

	private String yn(String v) {
	    if (v == null) return "미입력";
	    return "used".equals(v) || "possible".equals(v) || "yes".equals(v) ? "사용" : "미사용";
	}

}
