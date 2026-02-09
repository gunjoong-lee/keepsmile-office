package life.keepsmile.office.bean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class ReservationHistoryRow {
    private Integer idx;
    private LocalDateTime departure_datetime;
    private String departure_detail_address;
    private String destination_detail_address;
    private BigDecimal predicted_distance;
    private Integer predicted_duration;
    private Integer predicted_fee;
    private Integer visit_purpose;
}
