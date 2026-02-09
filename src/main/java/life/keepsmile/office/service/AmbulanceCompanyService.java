package life.keepsmile.office.service;

import life.keepsmile.office.bean.AmbulanceCompany;

public interface AmbulanceCompanyService extends DbService<AmbulanceCompany> {

    AmbulanceCompany getOneWithVehicles(Integer idx);

    int registWithVehicles(AmbulanceCompany dto);
    int modifyWithVehicles(AmbulanceCompany dto);

    Integer upsertCompanyIdxIfNeeded(AmbulanceCompany dto);
}
