package tests.data.enums;

public enum RegistrationMessages {
    REGISTRATION_SUCCESS("Your registration completed"),
    EMAIL_ALREADY_EXIST("The specified email already exists");

    public final String message;

    RegistrationMessages(String messageText) {
        this.message = messageText;
    }

    public String getMessage(){
        return message;
    }
}
