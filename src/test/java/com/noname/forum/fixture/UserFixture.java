package com.noname.forum.fixture;

import java.time.LocalDate;

import com.noname.forum.entity.User;

public class UserFixture {

    private UserFixture() {}
    
    public static User defaultUser1(){
        User user = new User();
        
        user.setUsername("test_username_1");
        user.setEmail("user_1@example.com");
        user.setName("test_name_1");
        user.setLastname("test_lastname_1");
        user.setBornIs(LocalDate.of(2000,1,1));
        user.setPhone("+11111111111");
        user.setPassword("test_password_1");
        user.setIsActive(true);
        user.setDescription("test_description_1");
        user.setUserRole(UserRoleFixture.usersRoles());
        
        return user;
    }

    public static User defaultUser2(){
        User user = new User();
        
        user.setUsername("test_user_2");
        user.setEmail("user_2@example.com");
        user.setName("test_name_2");
        user.setLastname("test_lastname_2");
        user.setBornIs(LocalDate.of(2000,2, 2));
        user.setPhone("+22222222222");
        user.setPassword("test_password_2");
        user.setIsActive(true);
        user.setDescription("test_description_2");
        user.setUserRole(UserRoleFixture.usersRoles());
        
        return user;
    }
}
