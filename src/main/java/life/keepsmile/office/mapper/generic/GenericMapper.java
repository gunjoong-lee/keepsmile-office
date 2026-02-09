package life.keepsmile.office.mapper.generic;

import java.util.List;

public interface GenericMapper<T> {
	
	List<T> getList(T t);
	int getTotalCount(T t);
	int regist(T t);
	int modify(T t);
	int delete(T t);
	
}
