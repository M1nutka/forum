package com.noname.forum.fixture;

import java.time.LocalDate;

import com.noname.forum.dto.user.UserRequestUpdate;

public class UserRequestUpdateFixture {
    
    public static UserRequestUpdate defaultRequestUpdate() {
        return new UserRequestUpdate("exemplerequest@gmail.com",
            "test_upd_name_1", "test_upd_lastname_1", LocalDate.of(2001,11,11),
            "+10101010101", "test_upd_description_1");
    }

    public static UserRequestUpdate incorrectRequest() {
        return new UserRequestUpdate("erroe", "er", null, null, null, null);
    }
}
