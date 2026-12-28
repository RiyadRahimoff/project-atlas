package com.bookflow.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserPhoneNumberRequest {
    @NotBlank(message = "Prefix cannot be empty")
    @NotNull(message = "Prefix cannot be null")
    String phonePrefix;
    @NotBlank(message = "Number cannot be empty")
    @NotNull(message = "Number cannot be null")
    String phoneNumber;
}
