package life.keepsmile.office.serviceImpl;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;

import life.keepsmile.office.bean.Users;
import life.keepsmile.office.config.PaginationInfo;
import life.keepsmile.office.mapper.UsersMapper;
import life.keepsmile.office.service.DbService;

@Service
public class UsersServiceImpl implements DbService<Users> {

    @Autowired
    private UsersMapper usersMapper;

    @Cacheable(value = "Users")
    @Override
    public List<Users> getList(Users param) {
        List<Users> list = Collections.emptyList();

        int totalCount = usersMapper.getTotalCount(param);

        PaginationInfo paginationInfo = new PaginationInfo(param);
        paginationInfo.setTotalRecordCount(totalCount);

        param.setPaginationInfo(paginationInfo);

        if (totalCount > 0) {
            list = usersMapper.getList(param);
        }

        return list;
    }

    @Override
    public int regist(Users param) {
        return usersMapper.regist(param);
    }

    @Override
    public int modify(Users param) {
        return usersMapper.modify(param);
    }

    @Override
    public int delete(Users param) {
        return usersMapper.delete(param);
    }

    @Override
    public int getTotalCount(Users param) {
        return usersMapper.getTotalCount(param);
    }
}
