package life.keepsmile.office.mapper;

import org.apache.ibatis.annotations.Mapper;
import life.keepsmile.office.bean.AmbulanceCompany;
import life.keepsmile.office.mapper.generic.GenericMapper;

@Mapper
public interface AmbulanceCompanyMapper extends GenericMapper<AmbulanceCompany> {

    /** 예약 등록 시: 업체명+대표자 기준 최소 업서트(없으면 insert / 있으면 idx 반환) */
    int upsertMinimal(AmbulanceCompany company);

    /** (선택) 업체명+대표자 정확히 1건 조회 */
    AmbulanceCompany getOneByNameRep(AmbulanceCompany company);
}
