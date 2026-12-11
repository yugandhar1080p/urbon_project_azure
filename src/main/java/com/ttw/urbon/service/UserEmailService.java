package com.ttw.urbon.service;

public interface UserEmailService {

    void sendRegistrationMail(
            String userId,
            String fullName,
            String mobileNumber,
            String email);
}