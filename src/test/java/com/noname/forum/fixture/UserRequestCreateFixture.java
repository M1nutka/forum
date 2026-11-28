package com.noname.forum.fixture;

import java.time.LocalDate;

import com.noname.forum.dto.user.UserRequestCreate;

public class UserRequestCreateFixture {
    
    public static UserRequestCreate defaultRequestCreate1() {
        return new UserRequestCreate("test_create_username_1", "test_create_1@example.com",
            "test_create_name_1", "test_create_lastname_1", LocalDate.of(2000, 1, 1),
            "+11111111111", "test_create_password_1", "test_create_description_1");
    }

    public static UserRequestCreate defaultRequestCreate2() {
        return new UserRequestCreate("test_create_username_2", "test_create_2@example.com",
            "test_create_name_2", "test_create_lastname_2", LocalDate.of(2000, 2, 2),
            "+22222222222", "test_create_password_2", "test_create_description_2");
    }

    public static UserRequestCreate defaultRequestCreate3() {
        return new UserRequestCreate("test_create_username_3", "test_create_3@example.com",
            "test_create_name_3", "test_create_lastname_3", LocalDate.of(2000, 3, 3),
            "+33333333333", "test_create_password_3", "test_create_description_3");
    }

    public static UserRequestCreate incorrectRequestCreate() {
        return new UserRequestCreate("er", "error", null,
            null, null, null, null, null);
    }
}
