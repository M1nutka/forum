package com.noname.forum.fixture;

import java.time.LocalDate;

import com.noname.forum.dto.user.UserSummeryResponse;

public class UserResponseFixture {
    
    private UserResponseFixture() {}
    
    public static UserSummeryResponse defaultUser(){
        UserSummeryResponse user = new UserSummeryResponse(
            1L,
            "NiAl",
            "Nill",
            "Amstrong",
            LocalDate.of(1934,12,12),
            true,
            "I am Nill Amstrong",
            UserRoleFixture.usersRoles()
        );
        
        return user;
    }

    public static UserSummeryResponse defaultUser2(){
        UserSummeryResponse user = new UserSummeryResponse(
            3L,
            "ogurchikRick",
            "Rick",
            "Sanches",
            LocalDate.of(1988, 12, 21),
            true,
            "I am Ogurchik Rick",
            UserRoleFixture.usersRoles()
        );
        
        return user;
    }

    public static UserSummeryResponse defaultAdmin(){
        UserSummeryResponse user = new UserSummeryResponse(
            2L,
            "admin",
            "Hatoshi",
            "Nakimura",
            LocalDate.of(1970,12,12),
            true,
            "I am Hatoshi",
            UserRoleFixture.adminRoles()
        );
        
        return user;
    }

}
