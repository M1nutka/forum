package com.noname.forum.fixture;

import java.time.LocalDateTime;

import com.noname.forum.entity.Post;

public class PostFixture {
    
    public static Post defaultPost1() {
        return new Post(
            1L,
            UserFixture.defaultUser1(),
            "test_title_1",
            "test_description_1",
            LocalDateTime.of(2026, 1, 1, 1, 1)
        );
    }

    public static Post defaultPost2() {
        return new Post(
            2L,
            UserFixture.defaultUser2(),
            "test_title_2",
            "test_description_2",
            LocalDateTime.of(2026, 2, 2, 2, 2)
        );
    }

    public static Post defaultReqPost3() {
        return new Post(
            3L,
            UserFixture.defaultUser1(),
            "test_req_title_1",
            "test_req_description_1",
            LocalDateTime.of(2026, 1, 1, 1, 1)
        );
    }
}
