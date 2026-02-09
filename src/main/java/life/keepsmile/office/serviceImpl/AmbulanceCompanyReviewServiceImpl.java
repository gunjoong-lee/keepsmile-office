package life.keepsmile.office.serviceImpl;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import life.keepsmile.office.bean.AmbulanceCompanyReview;
import life.keepsmile.office.config.PaginationInfo;
import life.keepsmile.office.mapper.AmbulanceCompanyReviewMapper;
import life.keepsmile.office.service.AmbulanceCompanyReviewService;

@Service
public class AmbulanceCompanyReviewServiceImpl implements AmbulanceCompanyReviewService {

    @Autowired
    private AmbulanceCompanyReviewMapper ambulanceCompanyReviewMapper;

    @Override
    public int regist(AmbulanceCompanyReview param) {
        return ambulanceCompanyReviewMapper.regist(param);
    }

    @Override
    public List<AmbulanceCompanyReview> getList(AmbulanceCompanyReview param) {

        // 프로젝트 패턴(ReservationsServiceImpl)과 동일하게 페이징 세팅
        int totalCount = ambulanceCompanyReviewMapper.getTotalCount(param);

        PaginationInfo paginationInfo = new PaginationInfo(param);
        paginationInfo.setTotalRecordCount(totalCount);

        param.setPaginationInfo(paginationInfo);

        if (totalCount <= 0) {
            return Collections.emptyList();
        }
        return ambulanceCompanyReviewMapper.getList(param);
    }

    @Override
    public int getTotalCount(AmbulanceCompanyReview param) {
        return ambulanceCompanyReviewMapper.getTotalCount(param);
    }

    @Override
    public int modify(AmbulanceCompanyReview param) {
        return ambulanceCompanyReviewMapper.modify(param);
    }

    @Override
    public int delete(AmbulanceCompanyReview param) {
        return ambulanceCompanyReviewMapper.delete(param);
    }

    @Override
    @Transactional
    public int registByReservation(Integer ambulanceCompanyIdx, Integer reservationIdx, String reviewText) {

        if (ambulanceCompanyIdx == null) {
            throw new IllegalArgumentException("ambulanceCompanyIdx is required");
        }

        if (reviewText == null || reviewText.trim().isEmpty()) {
            return 0; // 리뷰 없으면 저장 안 함
        }

        AmbulanceCompanyReview r = new AmbulanceCompanyReview();
        r.setAmbulance_company_idx(ambulanceCompanyIdx);
        r.setReservation_idx(reservationIdx);
        r.setReview_text(reviewText.trim());

        return ambulanceCompanyReviewMapper.regist(r);
    }
}
