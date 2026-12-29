package com.bookflow.user.dto.request;

import com.bookflow.user.enums.PhonePrefix;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserPhoneNumberRequest {

    @NotNull(message = "Prefix cannot be null")
    private PhonePrefix phonePrefix;

    @NotBlank(message = "Number cannot be empty")
    private String phoneNumber;
}