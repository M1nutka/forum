package com.noname.forum.fixture;

import com.noname.forum.dto.jwt.JwtRequest;

public class JwtRequestFixture {
        private JwtRequestFixture() {}

        public static JwtRequest defultJwtRequest() {
                return new JwtRequest(
                        "test_create_username_1",
                        "test_create_password_1"
                );
        }

        public static JwtRequest defultJwtRequest2() {
                return new JwtRequest(
                        "test_create_username_2",
                        "test_create_password_2"
                );
        }

        public static JwtRequest PasswordIncorrectJwtRequest() {
                return new JwtRequest(
                        "test_create_username_1",
                        "test_uncorrect_password"
                );
        }
}
