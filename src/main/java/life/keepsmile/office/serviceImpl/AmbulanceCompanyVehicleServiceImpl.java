package life.keepsmile.office.serviceImpl;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import life.keepsmile.office.bean.AmbulanceCompanyVehicle;
import life.keepsmile.office.config.PaginationInfo;
import life.keepsmile.office.mapper.AmbulanceCompanyVehicleMapper;
import life.keepsmile.office.service.AmbulanceCompanyVehicleService;

@Service
public class AmbulanceCompanyVehicleServiceImpl implements AmbulanceCompanyVehicleService {

    @Autowired
    private AmbulanceCompanyVehicleMapper vehicleMapper;

    @Override
    public List<AmbulanceCompanyVehicle> getList(AmbulanceCompanyVehicle params) {

        List<AmbulanceCompanyVehicle> list = Collections.emptyList();

        int totalCount = vehicleMapper.getTotalCount(params);

        PaginationInfo paginationInfo = new PaginationInfo(params);
        paginationInfo.setTotalRecordCount(totalCount);
        params.setPaginationInfo(paginationInfo);

        if (totalCount > 0) {
            list = vehicleMapper.getList(params);
        }

        return list;
    }

    @Override
    public int getTotalCount(AmbulanceCompanyVehicle params) {
        return vehicleMapper.getTotalCount(params);
    }

    @Override
    public int regist(AmbulanceCompanyVehicle dto) {
        if (dto == null) return 0;

        // 최소 검증 (원하시면 제거 가능)
        if (dto.getAmbulance_company_idx() == null) return 0;

        String vn = trim(dto.getVehicle_number());
        if (vn.isEmpty()) return 0;

        dto.setVehicle_number(vn);

        // mapper.regist는 "ON DUPLICATE KEY UPDATE delete_fl='n'" 형태로 가정
        return vehicleMapper.regist(dto);
    }

    @Override
    public int modify(AmbulanceCompanyVehicle dto) {
        if (dto == null) return 0;
        if (dto.getVehicle_idx() == null) return 0;

        // 차량번호 수정 시 trim
        if (dto.getVehicle_number() != null) {
            dto.setVehicle_number(trim(dto.getVehicle_number()));
        }

        return vehicleMapper.modify(dto);
    }

    @Override
    public int delete(AmbulanceCompanyVehicle dto) {
        if (dto == null) return 0;
        if (dto.getVehicle_idx() == null) return 0;

        // 물리삭제(필요할 때만 사용)
        return vehicleMapper.delete(dto);
    }

    /**
     * ✅ 업체 idx 기준으로 차량 전부 soft delete
     * params key: "ambulance_company_idx"
     */
    @Override
    @Transactional
    public int softDeleteByCompanyIdx(Map<String, Object> params) {

        if (params == null || params.isEmpty()) return 0;

        Object idxObj = params.get("ambulance_company_idx");
        Integer companyIdx = parseInt(idxObj);
        if (companyIdx == null) return 0;

        Map<String, Object> m = new HashMap<>();
        m.put("ambulance_company_idx", companyIdx);

        return vehicleMapper.softDeleteByCompanyIdx(m);
    }

    /* =========================
       내부 유틸
       ========================= */

    private String trim(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }

    private Integer parseInt(Object o) {
        if (o == null) return null;
        if (o instanceof Integer) return (Integer) o;
        if (o instanceof Long) return ((Long) o).intValue();
        if (o instanceof String) {
            try { return Integer.parseInt(((String) o).trim()); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }
}
