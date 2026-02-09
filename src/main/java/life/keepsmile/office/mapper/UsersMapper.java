package life.keepsmile.office.mapper;

import org.apache.ibatis.annotations.Mapper;
import life.keepsmile.office.bean.Users;
import life.keepsmile.office.mapper.generic.GenericMapper;

@Mapper
public interface UsersMapper extends GenericMapper<Users> {

}
