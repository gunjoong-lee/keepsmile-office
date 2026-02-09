package life.keepsmile.office.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import life.keepsmile.office.bean.AmbulanceCompany;
import life.keepsmile.office.bean.AmbulanceCompanyReview;
import life.keepsmile.office.bean.AmbulanceCompanyVehicle;
import life.keepsmile.office.service.AmbulanceCompanyReviewService;
import life.keepsmile.office.service.AmbulanceCompanyService;
import life.keepsmile.office.service.AmbulanceCompanyVehicleService;

@Controller
@RequestMapping("/admin/ambulance-company")
public class AdminAmbulanceCompanyController {

    @Autowired private AmbulanceCompanyService ambulanceCompanyService;
    @Autowired private AmbulanceCompanyVehicleService ambulanceCompanyVehicleService;
    @Autowired private AmbulanceCompanyReviewService ambulanceCompanyReviewService;

    /** 목록 */
    @GetMapping("")
    public String list(Model model, @ModelAttribute("params") AmbulanceCompany params) {
        List<AmbulanceCompany> ambulanceCompanyList = ambulanceCompanyService.getList(params);
        model.addAttribute("ambulanceCompanyList", ambulanceCompanyList);
        return "ambulance-company/ambulance-company-list";
    }

    /** 등록 페이지 */
    @GetMapping("/create")
    public String createForm(Model model) {
        // create에서 error 시 company를 내려주므로, 처음 진입에도 빈 company 넣어주면 편합니다(선택).
        if (!model.containsAttribute("company")) {
            model.addAttribute("company", new AmbulanceCompany());
        }
        return "ambulance-company/ambulance-company-create";
    }

    /** 등록 처리 */
    @PostMapping("/create")
    public String create(@ModelAttribute AmbulanceCompany company, Model model) {
        try {
            // 1) 회사 등록
            ambulanceCompanyService.regist(company); // useGeneratedKeys => company.idx 채워짐

            // 2) 차량번호 저장
            saveVehicles(company.getIdx(), company.getVehicle_numbers());

            return "redirect:/admin/ambulance-company";
        } catch (DuplicateKeyException e) {
            model.addAttribute("errorMessage", "이미 등록된 업체입니다. (업체명+대표자 중복)");
            model.addAttribute("company", company); // 입력값 유지
            return "ambulance-company/ambulance-company-create";
        }
    }

    /** 수정 페이지 */
    @GetMapping("/edit/{idx}")
    public String editForm(@PathVariable Integer idx,
                           @RequestParam(name = "reviewPageNo", defaultValue = "1") int reviewPageNo,
                           Model model) {

        AmbulanceCompany params = new AmbulanceCompany();
        params.setIdx(idx);

        List<AmbulanceCompany> list = ambulanceCompanyService.getList(params);
        if (list.isEmpty()) return "redirect:/admin/ambulance-company";

        AmbulanceCompany company = list.get(0);

        // ✅ vehicle_numbers_text -> vehicle_numbers(List)로 변환 (수정 폼 채우기)
        if (company.getVehicle_numbers_text() != null && !company.getVehicle_numbers_text().isBlank()) {
            List<String> nums = java.util.Arrays.stream(company.getVehicle_numbers_text().split("\\s*,\\s*"))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.toList());
            company.setVehicle_numbers(nums);
        } else {
            company.setVehicle_numbers(java.util.List.of());
        }

        // ==========================
        // ✅ 리뷰 리스트(10개 페이징) 추가
        // ==========================
        AmbulanceCompanyReview reviewParams = new AmbulanceCompanyReview();
        reviewParams.setAmbulance_company_idx(idx);
        reviewParams.setPaging_mode(true);
        reviewParams.setCurrentPageNo(reviewPageNo);
        reviewParams.setRecordsPerPage(10);

        List<AmbulanceCompanyReview> reviewList = ambulanceCompanyReviewService.getList(reviewParams);

        model.addAttribute("company", company);

        // ✅ 리뷰 관련 모델 추가
        model.addAttribute("reviewParams", reviewParams);
        model.addAttribute("reviewList", reviewList);

        return "ambulance-company/ambulance-company-edit";
    }


    /** 수정 처리 */
    @PostMapping("/edit/{idx}")
    public String edit(@PathVariable Integer idx, @ModelAttribute AmbulanceCompany company, Model model) {
        company.setIdx(idx);

        System.out.println("vehicle_numbers = " + company.getVehicle_numbers());
        
        try {
            // 1) 회사 정보 수정
            ambulanceCompanyService.modify(company);

            // 2) 차량번호 전체 교체(기존 삭제플래그 처리 후 재등록)
            replaceVehicles(idx, company.getVehicle_numbers());

            return "redirect:/admin/ambulance-company";
        } catch (DuplicateKeyException e) {
            // 업체명+대표자 유니크 충돌 시
            model.addAttribute("errorMessage", "이미 등록된 업체입니다. (업체명+대표자 중복)");
            // 폼 재표시를 위해 차량번호 리스트도 유지
            model.addAttribute("company", company);
            return "ambulance-company/ambulance-company-edit";
        }
    }

    /** 삭제 처리 */
    @PostMapping("/delete/{idx}")
    public String delete(@PathVariable Integer idx) {

        AmbulanceCompany params = new AmbulanceCompany();
        params.setIdx(idx);

        // (선택) 차량도 소프트삭제 하려면 여기서 먼저 처리 가능
        // softDeleteVehicles(idx);

        ambulanceCompanyService.delete(params);
        return "redirect:/admin/ambulance-company";
    }

    // ==========================
    // 차량번호 처리 유틸
    // ==========================

    /** 신규 저장: idx 기준 차량번호 insert */
    private void saveVehicles(Integer companyIdx, List<String> vehicleNumbers) {
        if (companyIdx == null) return;
        if (vehicleNumbers == null || vehicleNumbers.isEmpty()) return;

        for (String vn : vehicleNumbers) {
            if (vn == null) continue;
            vn = vn.trim();
            if (vn.isBlank()) continue;

            AmbulanceCompanyVehicle v = new AmbulanceCompanyVehicle();
            v.setAmbulance_company_idx(companyIdx);
            v.setVehicle_number(vn);
            v.setDelete_fl("n");

            ambulanceCompanyVehicleService.regist(v);
        }
    }

    /** 수정: 기존 차량을 delete_fl='y' 처리 후 새로 insert */
    private void replaceVehicles(Integer companyIdx, List<String> vehicleNumbers) {
        if (companyIdx == null) return;

        // 1) 기존 차량 소프트삭제
        AmbulanceCompanyVehicle delParams = new AmbulanceCompanyVehicle();
        delParams.setAmbulance_company_idx(companyIdx);
        ambulanceCompanyVehicleService.delete(delParams); 
        // ⚠️ 여기 delete()가 "실삭제"라면 위험합니다.
        // 실제로는 "DELETE_FL='y'로 변경"하는 mapper(id: softDeleteByCompanyIdx)로 바꾸는 걸 권장합니다.

        // 2) 새 차량 저장
        saveVehicles(companyIdx, vehicleNumbers);
    }
}
