package com.bookflow.user.controller;

import com.bookflow.auth.dto.request.DeleteAccountPasswordConfirmRequest;
import com.bookflow.auth.security.UserPrincipal;
import com.bookflow.user.dto.request.ChangePasswordRequest;
import com.bookflow.user.dto.request.UpdateUserPhoneNumberRequest;
import com.bookflow.user.dto.request.UpdateUserRequest;
import com.bookflow.user.dto.response.UserResponse;
import com.bookflow.user.service.concrete.UserServiceHandler;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@RestController
@RequestMapping("/user")
public class UserController {
    private final UserServiceHandler userServiceHandler;


    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public UserResponse getUserById(@AuthenticationPrincipal UserPrincipal principal) {
        return userServiceHandler.getUserById(principal.user().getId());
    }

    @PatchMapping("/me/change-password")
    @ResponseStatus(HttpStatus.OK)
    public String changePassword(@AuthenticationPrincipal UserPrincipal principal, @RequestBody ChangePasswordRequest request) {
        return userServiceHandler.changePassword(principal.user().getId(), request);
    }

    @PatchMapping("/me/update")
    @ResponseStatus(HttpStatus.OK)
    public UserResponse updateUser(@AuthenticationPrincipal UserPrincipal principal, @RequestBody UpdateUserRequest updateUser) {
        return userServiceHandler.updateUser(principal.user().getId(), updateUser);
    }

    @PatchMapping("/me/update/phone")
    public UserResponse updateUserPhoneNumber(@AuthenticationPrincipal UserPrincipal userPrincipal, @Valid @RequestBody UpdateUserPhoneNumberRequest updatePhone){
        return userServiceHandler.updateUserPhoneNumber(userPrincipal.user().getId(),updatePhone);
    }

    @PatchMapping("/me/deactivate")
    @ResponseStatus(HttpStatus.OK)
    public UserResponse deactivateUser(@AuthenticationPrincipal UserPrincipal principal) {
        return userServiceHandler.deactivateUser(principal.user().getId());
    }

    @DeleteMapping("/me/delete")
    @ResponseStatus(HttpStatus.OK)
    public String deleteUser(@AuthenticationPrincipal UserPrincipal principal
            , @RequestBody DeleteAccountPasswordConfirmRequest pass) {
        return userServiceHandler.deleteUser(principal.user().getId(), pass);
    }

    @PostMapping(
            value = "/profile-image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<String> uploadProfileImage(
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                userServiceHandler.uploadProfileImage(file)
        );
    }

    @DeleteMapping("/profile-image")
    public ResponseEntity<Void> deleteProfileImage() {

       userServiceHandler.deleteProfileImage();

        return ResponseEntity.noContent().build();
    }

}
