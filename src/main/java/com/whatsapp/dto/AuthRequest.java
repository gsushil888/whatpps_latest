package com.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthRequest(
    String username,
    String password,
    @Email(message = "Invalid email format") String email,
    @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "Invalid mobile number format") String mobile,
    String ssoToken
) {

    public boolean isPasswordLogin() {
        return username != null && password != null;
    }
    
    public boolean isEmailLogin() {
        return email != null && password == null;
    }
    
    public boolean isMobileLogin() {
        return mobile != null && password == null;
    }
    
    public boolean isSsoLogin() {
        return ssoToken != null;
    }
}


//package com.whatsapp.dto;
//
//import com.fasterxml.jackson.annotation.JsonIgnore;
//import com.fasterxml.jackson.annotation.JsonInclude;
//
//import jakarta.validation.constraints.Email;
//import jakarta.validation.constraints.Pattern;
//
//
//@JsonInclude(JsonInclude.Include.NON_NULL)
//public record AuthRequest(
//        String username,
//        String password,
//        @Email(message = "Invalid email format") String email,
//        @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "Invalid mobile number format") String mobile
//) {
//    public boolean isPasswordLogin() {
//        return username != null && password != null;
//    }
//
//    public boolean isEmailLogin() {
//        return email != null && password == null;
//    }
//
//    public boolean isMobileLogin() {
//        return mobile != null && password == null;
//    }
//}
