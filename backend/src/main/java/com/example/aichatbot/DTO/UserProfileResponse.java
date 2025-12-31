package com.example.aichatbot.DTO;

import lombok.Getter;

public class UserProfileResponse {

    private Long id;

    private String username;
    private String email;

    public void setUsername(String username) {
        this.username = username;
    }
    public String getUsername(){
        return username;
    }
    public void setId(Long id){
        this.id=id;
    }
    public Long getId(Long id){
        return id;
    }


    public  void setEmail(String email){
        this.email=email;
    }
    public String getEmail(){
        return email;
    }

}
