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
public class Reservations extends Criteria implements Serializable {

    private static final long serialVersionUID = 1L;

    private PaginationInfo paginationInfo;
    private Boolean paging_mode;

    private Integer idx;
    private Integer user_idx;

    private String departure_datetime;
    private String departure_detail_address;
    private String departure_detail_address2;
    private String destination_detail_address;
    private String destination_detail_address2;

    private String car_kind;
    private Integer is_night;

    private Double predicted_distance;
    private Integer predicted_duration;
    private Integer predicted_fee;

    private String patient_name;
    private String patient_phone_number;
    private Integer guardian_boarding;//보호자 탑승여부 0,1,2
    private String patient_phone_number2;//보호자 번호
    private String description;
    private String patient_relation;

    private Integer patient_age;
    private String patient_gender;
    private Integer patient_height;
    private Integer patient_weight;

    private String departure_elevator;
    private String destination_elevator;

    private String oxygen_support;
    private String sedation;
    private String back_carry;
    private String infusion;

    private String memo;

    private Integer visit_purpose; //병원방문목적
    private Integer ambulance_company_idx;//이용구급차
    
    // =========================
    // [폼 전용] 구급차 정보/리뷰 (DB 컬럼 아님)
    // =========================
    private String ambulance_company_name; // 업체명
    private String ambulance_ceo_name;     // 대표자
    private String ambulance_review;       // 리뷰(텍스트)
    
    private Integer delete_fl;
    private String created_at;
    private Integer created_by;
    private String updated_at;
    private Integer updated_by;
}
