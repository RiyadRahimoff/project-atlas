package com.bookflow.user.service.abstraction;

import com.bookflow.auth.dto.request.DeleteAccountPasswordConfirmRequest;
import com.bookflow.user.dto.request.ChangePasswordRequest;
import com.bookflow.user.dto.request.UpdateUserPhoneNumberRequest;
import com.bookflow.user.dto.request.UpdateUserRequest;
import com.bookflow.user.dto.response.UserResponse;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    UserResponse getUserById(Long id);

    UserResponse getUserByEmail(String email);

    UserResponse updateUser(Long id, UpdateUserRequest updateUser);

    UserResponse updateUserPhoneNumber(Long id, UpdateUserPhoneNumberRequest updateUserPhoneNumberRequest);

    String uploadProfileImage(MultipartFile file);

    void deleteProfileImage();

    UserResponse deactivateUser(Long id);

    String changePassword(Long id, ChangePasswordRequest request);

    String deleteUser(Long id, DeleteAccountPasswordConfirmRequest pass);

}
