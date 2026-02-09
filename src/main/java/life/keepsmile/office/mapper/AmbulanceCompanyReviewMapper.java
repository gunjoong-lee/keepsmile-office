package life.keepsmile.office.mapper;

import org.apache.ibatis.annotations.Mapper;

import life.keepsmile.office.bean.AmbulanceCompanyReview;
import life.keepsmile.office.mapper.generic.GenericMapper;

import org.apache.ibatis.annotations.Param;

@Mapper
public interface AmbulanceCompanyReviewMapper extends GenericMapper<AmbulanceCompanyReview> {

    String getLatestReviewTextByReservationIdx(@Param("reservationIdx") Integer reservationIdx);
    String getLatestReviewTextByCompanyIdx(@Param("companyIdx") Integer companyIdx);
}
