package com.noname.forum.repository.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.noname.forum.entity.User;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserDetailsMapper implements RowMapper<User>{

    private final UserSummaryMapper userRowMapper;

    @Override
    public User mapRow(ResultSet rs, int rowNum) throws SQLException {
        User user = userRowMapper.mapRow(rs, rowNum);
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        return user;
    }
    
}
