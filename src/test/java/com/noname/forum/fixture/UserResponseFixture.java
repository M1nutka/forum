package com.noname.forum.fixture;

import java.time.LocalDate;

import com.noname.forum.dto.user.UserSummeryResponse;

public class UserResponseFixture {
    
    private UserResponseFixture() {}
    
    public static UserSummeryResponse defaultUser(){
        UserSummeryResponse user = new UserSummeryResponse(
            null,
            "test_username_1",
            "test_name_1",
            "test_lastname_1",
            LocalDate.of(2000, 1, 1),
            true,
            "test_description_1",
            UserRoleFixture.usersRoles()
        );
        
        return user;
    }

    public static UserSummeryResponse defaultUser2(){
        UserSummeryResponse user = new UserSummeryResponse(
            null,
            "test_username_2",
            "test_name_2",
            "test_lastname_2",
            LocalDate.of(2000, 2, 2),
            true,
            "test_description_2",
            UserRoleFixture.usersRoles()
        );
        
        return user;
    }

    public static UserSummeryResponse createdUser3(){
        UserSummeryResponse user = new UserSummeryResponse(
            null,
            "test_create_username_1",
            "test_create_name_1",
            "test_create_lastname_1",
            LocalDate.of(2000, 1, 1),
            true,
            "test_create_description_1",
            UserRoleFixture.usersRoles()
        );
        
        return user;
    }

}
