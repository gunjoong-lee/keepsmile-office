package life.keepsmile.office.serviceImpl;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import life.keepsmile.office.bean.AmbulanceCompany;
import life.keepsmile.office.bean.AmbulanceCompanyVehicle;
import life.keepsmile.office.bean.Reservations;
import life.keepsmile.office.config.PaginationInfo;
import life.keepsmile.office.mapper.AmbulanceCompanyMapper;
import life.keepsmile.office.mapper.AmbulanceCompanyVehicleMapper;
import life.keepsmile.office.service.AmbulanceCompanyService;

@Service
public class AmbulanceCompanyServiceImpl implements AmbulanceCompanyService {

    @Autowired private AmbulanceCompanyMapper ambulanceCompanyMapper;
    @Autowired private AmbulanceCompanyVehicleMapper vehicleMapper;

    @Override
    public int regist(AmbulanceCompany dto) {
        return ambulanceCompanyMapper.regist(dto);
    }

    @Override
    public int modify(AmbulanceCompany dto) {
        return ambulanceCompanyMapper.modify(dto);
    }

    @Override
    public int delete(AmbulanceCompany dto) {
        return ambulanceCompanyMapper.delete(dto);
    }

    @Override
    public List<AmbulanceCompany> getList(AmbulanceCompany params) {
    	
        List<AmbulanceCompany> list = Collections.emptyList();

        int totalCount = ambulanceCompanyMapper.getTotalCount(params);

        PaginationInfo paginationInfo = new PaginationInfo(params);
        paginationInfo.setTotalRecordCount(totalCount);

        params.setPaginationInfo(paginationInfo);

        if (totalCount > 0) {
            list = ambulanceCompanyMapper.getList(params);
        }

        return list;
    }

    @Override
    public int getTotalCount(AmbulanceCompany params) {
        return ambulanceCompanyMapper.getTotalCount(params);
    }

    @Override
    public AmbulanceCompany getOneWithVehicles(Integer idx) {
        AmbulanceCompany p = new AmbulanceCompany();
        p.setIdx(idx);
        List<AmbulanceCompany> list = ambulanceCompanyMapper.getList(p);
        if (list == null || list.isEmpty()) return null;

        AmbulanceCompany company = list.get(0);

        AmbulanceCompanyVehicle vp = new AmbulanceCompanyVehicle();
        vp.setAmbulance_company_idx(idx);
        vp.setDelete_fl("n");
        company.setVehicles(vehicleMapper.getList(vp));

        // 화면 입력용 기본 세팅(필요 시)
        if (company.getVehicles() != null) {
            company.setVehicle_numbers(
                company.getVehicles().stream()
                    .map(AmbulanceCompanyVehicle::getVehicle_number)
                    .collect(Collectors.toList())
            );
        }

        return company;
    }

    @Override
    @Transactional
    public int registWithVehicles(AmbulanceCompany dto) {
        // 1) 업체 저장
        int rst = ambulanceCompanyMapper.regist(dto);
        if (rst != 1) return rst;

        // 2) 차량 저장
        syncVehicles(dto.getIdx(), dto.getVehicle_numbers());
        return rst;
    }

    @Override
    @Transactional
    public int modifyWithVehicles(AmbulanceCompany dto) {
        int rst = ambulanceCompanyMapper.modify(dto);
        if (rst != 1) return rst;

        syncVehicles(dto.getIdx(), dto.getVehicle_numbers());
        return rst;
    }

    /**
     * ✅ 업체명+대표자로 upsert해서 idx 확보 (중복업체 방지)
     * - Reservations 쪽에서 업체정보만 받아서 자동 생성/연결할 때 유용
     */
    @Override
    @Transactional
    public Integer upsertCompanyIdxIfNeeded(AmbulanceCompany dto) {
        if (dto == null) return null;

        String name = trim(dto.getCompany_name());
        String rep  = trim(dto.getRepresentative());

        if (name.isEmpty() || rep.isEmpty()) return null;

        dto.setCompany_name(name);
        dto.setRepresentative(rep);

        ambulanceCompanyMapper.upsertMinimal(dto); // dto.idx 세팅됨
        return dto.getIdx();
    }

    /* =========================
       내부 유틸: 차량번호 동기화
       ========================= */
    private void syncVehicles(Integer companyIdx, List<String> vehicleNumbers) {
        if (companyIdx == null) return;

        // 입력 정리: trim + 공백 제거 + 중복 제거
        List<String> cleaned = (vehicleNumbers == null ? Collections.emptyList() : vehicleNumbers)
                .stream()
                .map(this::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.toList());

        // 1) 기존 차량 전부 soft delete
        Map<String, Object> m = new HashMap<>();
        m.put("ambulance_company_idx", companyIdx);
        vehicleMapper.softDeleteByCompanyIdx(m);

        // 2) 넘어온 차량번호들을 UPSERT로 되살리거나 추가
        for (String vn : cleaned) {
            AmbulanceCompanyVehicle v = new AmbulanceCompanyVehicle();
            v.setAmbulance_company_idx(companyIdx);
            v.setVehicle_number(vn);
            vehicleMapper.regist(v); // ON DUPLICATE KEY UPDATE delete_fl='n'
        }
    }

    private String trim(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }
}
