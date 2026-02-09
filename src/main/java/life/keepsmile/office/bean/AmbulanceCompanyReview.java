package life.keepsmile.office.bean;

import java.io.Serializable;
import java.time.LocalDateTime;

import life.keepsmile.office.config.Criteria;
import life.keepsmile.office.config.PaginationInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

@Getter
@Setter
@ToString
public class AmbulanceCompanyReview extends Criteria implements Serializable {

    private static final long serialVersionUID = 1L;

    private PaginationInfo paginationInfo;
    private Boolean paging_mode = false;
    
    private Integer idx;

    private Integer ambulance_company_idx;
    private Integer reservation_idx;

    private String review_text;

    private LocalDateTime created_at;

    // ✅ 화면 표시용(Reservations JOIN 결과)
    private String departure_datetime;    // 출발시간(문자열로 받아도 편함)
    private String departure_address;     // 출발지 (addr1 + addr2)
    private String destination_address;   // 도착지 (addr1 + addr2)
    
    @Override
    public String makeQueryString(int pageNo) {

        UriComponents uriComponents = UriComponentsBuilder.newInstance()
                .queryParam("reviewPageNo", pageNo)
                // 필요하면 유지
                .queryParam("recordsPerPage", getRecordsPerPage())
                .queryParam("pageSize", getPageSize())
                .build()
                .encode();

        return uriComponents.toUriString();
    }
}
