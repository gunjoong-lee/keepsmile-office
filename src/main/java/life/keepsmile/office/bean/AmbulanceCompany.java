package life.keepsmile.office.bean;

import java.io.Serializable;
import java.util.List;

import life.keepsmile.office.config.Criteria;
import life.keepsmile.office.config.PaginationInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AmbulanceCompany extends Criteria implements Serializable {

    private static final long serialVersionUID = 1L;

    private PaginationInfo paginationInfo;
    private Boolean paging_mode;

    private Integer idx;

    private String company_name;
    private String representative;
    private String region;
    private String phone_number;

    private String created_at;

    /** 화면에서 입력받는 차량번호들 */
    private List<String> vehicle_numbers;

    /** DB에서 조회된 차량 row들(조회/수정폼 채우기용) ✅ 추가 */
    private List<AmbulanceCompanyVehicle> vehicles;
    
    private String vehicle_numbers_text;
}
