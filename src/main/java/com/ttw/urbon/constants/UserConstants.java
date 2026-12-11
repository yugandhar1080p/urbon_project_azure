package com.ttw.urbon.constants;

public class UserConstants {
	private UserConstants() {
    }

    public static final String USER_OBJECT_NULL = "User object is null";
    public static final String FULL_NAME_MANDATORY = "Full Name is mandatory";
    public static final String MOBILE_NUMBER_MANDATORY = "Mobile Number is mandatory";
    public static final String ID_MANDATORY = "User Id is mandatory";
    public static final String USER_NOT_FOUND = "User not found with Id : ";
    public static final String FAILED_TO_SAVE_USER = "Failed to save user";
    public static final String UPDATED_SUCCESSFULLY = "User Updated Successfully";
    public static final String DELETED_SUCCESSFULLY = "User Deleted Successfully";

    public static final String ID = "id";
    public static final String FULL_NAME = "fullName";
    public static final String MOBILE_NUMBER = "mobileNumber";
    public static final String EMAIL = "email";
    
    public static final String SEND_LOGIN_MAIL_API = "/send-login-mail";

    public static final String EMAIL_SUBJECT = "User Login";

    public static final String EMAIL_BODY =
            "Welcome to TTW urbon\n\nThanks,\nTTW.";

    public static final String EMAIL_SENT_SUCCESSFULLY =
            "Email sent successfully";

    public static final String EMAIL_REQUIRED =
            "Email address is required";
    
    public static final String REGISTRATION_EMAIL_SUBJECT =
            "User Save/Register";

    public static final String REGISTRATION_EMAIL_TEMPLATE =
            "user-registration-email";

    public static final String REGISTRATION_EMAIL_STARTED =
            "Started sending registration email to {}";

    public static final String REGISTRATION_EMAIL_SENT =
            "Registration email sent successfully to {}";

    public static final String REGISTRATION_EMAIL_FAILED =
            "Exception while sending registration email to {} : {}";
}
