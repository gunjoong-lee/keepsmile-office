package life.keepsmile.office.service;

import life.keepsmile.office.bean.AmbulanceCompanyReview;

public interface AmbulanceCompanyReviewService extends DbService<AmbulanceCompanyReview> {

    // (편의 메서드) 예약 등록 플로우에서 바로 호출용
    int registByReservation(Integer ambulanceCompanyIdx, Integer reservationIdx, String reviewText);
}
