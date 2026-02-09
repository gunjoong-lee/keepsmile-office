package life.keepsmile.office.service;

import java.util.Map;

import life.keepsmile.office.bean.AmbulanceCompanyVehicle;

public interface AmbulanceCompanyVehicleService extends DbService<AmbulanceCompanyVehicle> {
	int softDeleteByCompanyIdx(Map<String, Object> params); 
}
