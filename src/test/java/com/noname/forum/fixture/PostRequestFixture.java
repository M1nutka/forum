package com.noname.forum.fixture;

import com.noname.forum.dto.post.PostRequest;

public class PostRequestFixture {
    
    public static PostRequest defaultPost(){
        return new  PostRequest(
            "test_req_title_1",
            "test_req_description_1"
        );
    }

    public static PostRequest defaultPost2(){
        return new  PostRequest(
            "test_req_title_2",
            "test_req_decription_2"
        );
    }

    public static PostRequest incorrectPost(){
        return new  PostRequest(
            null,
            "er"
        );
    }

}
