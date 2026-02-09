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
public class Users extends Criteria implements Serializable {

    private static final long serialVersionUID = 1L;

    private PaginationInfo paginationInfo;
    private Boolean paging_mode;

    private Integer idx;
    private String user_nm;
    private String user_phone_num;
    private Integer delete_fl;
    private String created_at;
    private Integer created_by;
    private String updated_at;
    private Integer updated_by;

}
