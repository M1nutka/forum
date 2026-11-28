package com.noname.forum.fixture;

import java.time.LocalDateTime;

import com.noname.forum.dto.post.AuthorResponse;
import com.noname.forum.dto.post.PostResponse;

public class PostResponseFixture {
    
    public static PostResponse defaultPostResponse1() {
        return new PostResponse(
            null,
            "test_title_1",
            "test_description_1",
            LocalDateTime.of(2026, 1, 1, 1, 1),
            new AuthorResponse(
                UserFixture.defaultUser1().getId(),
                UserFixture.defaultUser1().getUsername()
            )
        );
    }

    public static PostResponse defaultPostResponse2() {
        return new PostResponse(
            null,
            "test_title_2",
            "test_description_2",
            LocalDateTime.of(2026, 2, 2, 2, 2),
            new AuthorResponse(
                UserFixture.defaultUser2().getId(),
                UserFixture.defaultUser2().getUsername()
            )
        );
    }

    public static PostResponse defaultPostResponse3() {
        return new PostResponse(
            null,
            "test_title_3",
            "test_description_3",
            LocalDateTime.of(2026, 3, 3, 3, 3),
            new AuthorResponse(
                UserFixture.defaultUser2().getId(),
                UserFixture.defaultUser2().getUsername()
            )
        );
    }
}
