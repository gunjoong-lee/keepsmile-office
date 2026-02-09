package life.keepsmile.office.bean;

import java.io.Serializable;

import life.keepsmile.office.config.Criteria;
import life.keepsmile.office.config.PaginationInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AmbulanceCompanyVehicle extends Criteria implements Serializable {

    private static final long serialVersionUID = 1L;

    private PaginationInfo paginationInfo;

    private Integer vehicle_idx;
    private Integer ambulance_company_idx;
    private String vehicle_number;

    private String created_at;
    private String updated_at;
    private String delete_fl;
}
