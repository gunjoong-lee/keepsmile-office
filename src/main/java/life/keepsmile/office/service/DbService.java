package life.keepsmile.office.service;

import java.util.List;

public interface DbService<T> {

	public List<T> getList(T t);
	public int getTotalCount(T t);
	public int regist(T t);
	public int modify(T t);
	public int delete(T t);
}
