package life.keepsmile.office.serviceImpl;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import life.keepsmile.office.bean.AmbulanceCompany;
import life.keepsmile.office.bean.ReservationHistoryRow;
import life.keepsmile.office.bean.Reservations;
import life.keepsmile.office.config.PaginationInfo;
import life.keepsmile.office.mapper.AmbulanceCompanyMapper;
import life.keepsmile.office.mapper.AmbulanceCompanyReviewMapper;
import life.keepsmile.office.mapper.ReservationsMapper;
import life.keepsmile.office.service.AmbulanceCompanyReviewService;
import life.keepsmile.office.service.ReservationsService;

@Service
public class ReservationsServiceImpl implements ReservationsService {

    @Autowired private ReservationsMapper reservationsMapper;
    @Autowired private AmbulanceCompanyMapper ambulanceCompanyMapper;
    @Autowired private AmbulanceCompanyReviewMapper ambulanceCompanyReviewMapper;

    // ✅ 리뷰는 Mapper가 아니라 Service로 처리(편의 메서드 registByReservation 사용)
    @Autowired private AmbulanceCompanyReviewService ambulanceCompanyReviewService;

    @Cacheable(value = "Reservations")
    @Override
    public List<Reservations> getList(Reservations param) {
        List<Reservations> list = Collections.emptyList();

        int totalCount = reservationsMapper.getTotalCount(param);

        PaginationInfo paginationInfo = new PaginationInfo(param);
        paginationInfo.setTotalRecordCount(totalCount);

        param.setPaginationInfo(paginationInfo);

        if (totalCount > 0) {
            list = reservationsMapper.getList(param);
        }

        return list;
    }

    @Override
    public int regist(Reservations param) {
        return reservationsMapper.regist(param);
    }

    @Override
    public int modify(Reservations param) {
        return reservationsMapper.modify(param);
    }

    @Override
    public int delete(Reservations param) {
        return reservationsMapper.delete(param);
    }

    @Override
    public int getTotalCount(Reservations param) {
        return reservationsMapper.getTotalCount(param);
    }

    // =========================
    // 신규: 리뷰 포함 등록/수정
    // =========================
    @Override
    @Transactional
    public int registWithAmbulanceReview(Reservations r) {

        Integer companyIdx = upsertCompanyIdxIfNeeded(r);
        r.setAmbulance_company_idx(companyIdx);

        int rst = reservationsMapper.regist(r); // useGeneratedKeys로 r.idx 채워짐

        // ✅ 리뷰는 리뷰 서비스로 저장
        if (rst == 1 && companyIdx != null) {
            String review = trim(r.getAmbulance_review());
            if (!review.isEmpty()) {
                ambulanceCompanyReviewService.registByReservation(
                    companyIdx.intValue(),
                    r.getIdx() == null ? null : r.getIdx().intValue(),
                    review
                );
            }
        }

        return rst;
    }

    @Override
    @Transactional
    public int modifyWithAmbulanceReview(Reservations r) {

        // 1) 업체명+대표자 입력 시 upsert → 새 idx 확보
        Integer companyIdx = upsertCompanyIdxIfNeeded(r);

        // 2) 예약 레코드에 저장될 최종 업체 idx 결정 (fallback)
        Integer finalCompanyIdx = (companyIdx != null) ? companyIdx : r.getAmbulance_company_idx();

        // 3) 업체명이 새로 들어온 경우에만 idx 갱신
        if (companyIdx != null) {
            r.setAmbulance_company_idx(companyIdx);
        }

        // 4) 예약 수정
        int rst = reservationsMapper.modify(r);

        // 5) ✅ 리뷰는 "최종 업체 idx"가 있으면 추가 저장 (리뷰만 입력해도 저장됨)
        if (rst == 1 && finalCompanyIdx != null) {
            String review = trim(r.getAmbulance_review());
            if (!review.isEmpty()) {
                ambulanceCompanyReviewService.registByReservation(
                    finalCompanyIdx.intValue(),
                    r.getIdx() == null ? null : r.getIdx().intValue(),
                    review
                );
            }
        }

        return rst;
    }


    private Integer upsertCompanyIdxIfNeeded(Reservations r) {
        String name = trim(r.getAmbulance_company_name());
        String rep  = trim(r.getAmbulance_ceo_name());
        if (name.isEmpty() || rep.isEmpty()) return null;

        AmbulanceCompany c = new AmbulanceCompany();
        c.setCompany_name(name);
        c.setRepresentative(rep);

        // ✅ AmbulanceCompanyMapper.xml 의 upsertMinimal 사용 (selectKey로 idx 채워짐)
        ambulanceCompanyMapper.upsertMinimal(c);

        return c.getIdx();
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }

    @Override
    public String getLatestAmbulanceReviewText(Integer companyIdx, Integer reservationIdx) {

        // ✅ 지금 데이터 구조상 reservation_idx=7로 들어있으니 이게 1순위
        if (reservationIdx != null) {
            String t = ambulanceCompanyReviewMapper.getLatestReviewTextByReservationIdx(reservationIdx);
            if (t != null && !t.trim().isEmpty()) return t;
        }

        // (옵션) 업체 기준 fallback
        if (companyIdx != null) {
            String t = ambulanceCompanyReviewMapper.getLatestReviewTextByCompanyIdx(companyIdx);
            if (t != null && !t.trim().isEmpty()) return t;
        }

        return "";
    }

	@Override
    public List<ReservationHistoryRow> getHistoryByPatient(String name, String phone, int limit) {
        return reservationsMapper.getHistoryByPatient(name, phone, limit);
    }

}
