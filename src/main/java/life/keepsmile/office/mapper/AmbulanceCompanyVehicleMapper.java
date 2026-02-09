package life.keepsmile.office.mapper;

import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import life.keepsmile.office.bean.AmbulanceCompanyVehicle;
import life.keepsmile.office.mapper.generic.GenericMapper;

@Mapper
public interface AmbulanceCompanyVehicleMapper extends GenericMapper<AmbulanceCompanyVehicle>{

    int softDeleteByCompanyIdx(Map<String, Object> params); // ✅ 추가
}
