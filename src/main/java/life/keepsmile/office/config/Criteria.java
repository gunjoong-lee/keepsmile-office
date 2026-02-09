package life.keepsmile.office.config;


import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Criteria {

	/** 현재 페이지 번호 */
	private int currentPageNo;

	/** 페이지당 출력할 데이터 개수 */
	private int recordsPerPage;

	/** 화면 하단에 출력할 페이지 사이즈 */
	private int pageSize;

	/** 검색 키워드 */
	private String searchKeyword;

	/** 검색 유형 */
	private String searchType;
	
	/** 대분류 */
	private String category;
	
	/** 중분류 */
	private String category_sub;

	/** 시작일 */
	private String start_dt;
	
	/** 종료일 */
	private String end_dt;
	
	public Criteria() {
		this.currentPageNo = 1;
		this.recordsPerPage = 50;
		this.pageSize = 10;
	}
	
	public Criteria(int currentPageNo,int recordsPerPage,int pageSize) {
		this.currentPageNo = currentPageNo;
		this.recordsPerPage = recordsPerPage;
		this.pageSize = pageSize;
	}

	public int getStartPage() {
		return (currentPageNo - 1) * recordsPerPage;
	}
	
	public String makeQueryString(int pageNo) {

		UriComponents uriComponents = UriComponentsBuilder.newInstance()
				.queryParam("currentPageNo", pageNo)
				.queryParam("recordsPerPage", recordsPerPage)
				.queryParam("pageSize", pageSize)
				.queryParam("searchType", searchType)
				.queryParam("searchKeyword", searchKeyword)
				.queryParam("category", category)
				.queryParam("category_sub", category_sub)
				.queryParam("start_dt", start_dt)
				.queryParam("end_dt", end_dt)
				.build()
				.encode();

		return uriComponents.toUriString();
	}

}