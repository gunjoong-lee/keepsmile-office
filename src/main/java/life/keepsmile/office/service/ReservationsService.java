package life.keepsmile.office.service;

import java.util.List;

import life.keepsmile.office.bean.ReservationHistoryRow;
import life.keepsmile.office.bean.Reservations;

public interface ReservationsService extends DbService<Reservations> {


    /** 예약 등록 + (업체 upsert) + (리뷰 insert) */
    int registWithAmbulanceReview(Reservations r);

    /** 예약 수정 + (업체 upsert) + (리뷰 insert - 입력된 경우만, 추가 리뷰로 저장) */
    int modifyWithAmbulanceReview(Reservations r);
    
    String getLatestAmbulanceReviewText(Integer companyIdx, Integer reservationIdx);
    
    public List<ReservationHistoryRow> getHistoryByPatient(String name, String phone, int limit);

}
