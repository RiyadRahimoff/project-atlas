
package com.bookflow.user.service.concrete;

import com.bookflow.auth.dto.request.DeleteAccountPasswordConfirmRequest;
import com.bookflow.auth.repository.RefreshTokenRepository;
import com.bookflow.exception.InvalidCredentialsException;
import com.bookflow.exception.InvalidRoleException;
import com.bookflow.exception.UserNotFoundException;
import com.bookflow.exception.UserStatusPendingException;
import com.bookflow.storage.dto.UploadResponse;
import com.bookflow.storage.service.abstraction.CloudinaryService;
import com.bookflow.storage.service.concrete.CloudinaryServiceHandler;
import com.bookflow.user.dto.request.ChangePasswordRequest;
import com.bookflow.user.dto.request.UpdateUserPhoneNumberRequest;
import com.bookflow.user.dto.request.UpdateUserRequest;
import com.bookflow.user.dto.response.UserResponse;
import com.bookflow.user.entity.UserEntity;
import com.bookflow.user.enums.PhonePrefix;
import com.bookflow.user.enums.StatusEnum;
import com.bookflow.user.enums.UserEnum;
import com.bookflow.user.mapper.UserMapper;
import com.bookflow.user.repository.UserRepository;
import com.bookflow.user.service.abstraction.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceHandler implements UserService {

    private final UserRepository userRepository;
    private final CloudinaryServiceHandler cloudinaryServiceHandler;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryService cloudinaryService;
    private final RefreshTokenRepository refreshTokenRepository;

    private static final String PROFILE_IMAGE_FOLDER =
            "bookflow/profile-images";

    @Override
    public UserResponse getUserById(Long id) {

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found!")
                );

        if (user.getStatus() == StatusEnum.PENDING
                || user.getStatus() == StatusEnum.BLOCKED) {

            throw new UserStatusPendingException(
                    "User status is PENDING or BLOCKED and profile cannot show"
            );
        }

        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse getUserByEmail(String email) {

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User does not exist with this email: " + email
                        )
                );

        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse updateUser(Long id, UpdateUserRequest updateUser) {

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        if (user.getStatus() == StatusEnum.PENDING
                || user.getStatus() == StatusEnum.BLOCKED) {

            throw new UserStatusPendingException(
                    "User status is PENDING or BLOCKED and profile cannot update"
            );
        }

        if (updateUser.getFirstName() != null
                && !updateUser.getFirstName().isBlank()) {

            user.setFirstName(updateUser.getFirstName());
        }

        if (updateUser.getLastName() != null
                && !updateUser.getLastName().isBlank()) {

            user.setLastName(updateUser.getLastName());
        }

        UserEntity savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse updateUserPhoneNumber(
            Long id,
            UpdateUserPhoneNumberRequest request
    ) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found!")
                );

        if (user.getStatus() == StatusEnum.PENDING
                || user.getStatus() == StatusEnum.BLOCKED) {
            throw new UserStatusPendingException(
                    "User status is PENDING or BLOCKED and profile cannot update"
            );
        }

        user.setPhonePrefix(request.getPhonePrefix());
        user.setPhoneNumber(request.getPhoneNumber().trim());

        UserEntity savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional
    public String uploadProfileImage(MultipartFile file) {

        UserEntity user = getCurrentUser();

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        Set<String> allowedTypes = Set.of(
                "image/jpeg",
                "image/png",
                "image/webp"
        );

        String contentType = file.getContentType();

        if (contentType == null || !allowedTypes.contains(contentType)) {
            throw new IllegalArgumentException(
                    "Unsupported image format"
            );
        }

        String oldPublicId = user.getProfileImagePublicId();

        UploadResponse uploadResponse = cloudinaryService.upload(
                file,
                PROFILE_IMAGE_FOLDER
        );

        try {

            user.setProfileImageUrl(uploadResponse.imageUrl());
            user.setProfileImagePublicId(uploadResponse.publicID());

            userRepository.save(user);

        } catch (RuntimeException e) {

            try {
                cloudinaryService.deleteImage(uploadResponse.publicID());
            } catch (RuntimeException cleanupException) {
                e.addSuppressed(cleanupException);
            }

            throw e;
        }

        if (oldPublicId != null && !oldPublicId.isBlank()) {

            try {
                cloudinaryService.deleteImage(oldPublicId);
            } catch (RuntimeException e) {
                log.error(
                        "Failed to delete old profile image: {}",
                        oldPublicId,
                        e
                );
            }
        }

        return uploadResponse.imageUrl();
    }

    @Override
    public void deleteProfileImage() {

        UserEntity user = getCurrentUser();

        String publicId = user.getProfileImagePublicId();

        if (publicId == null || publicId.isBlank()) {
            throw new IllegalStateException("Profile image not found");
        }

        cloudinaryService.deleteImage(publicId);

        user.setProfileImageUrl(null);
        user.setProfileImagePublicId(null);

        userRepository.save(user);
    }

    @Override
    public UserResponse deactivateUser(Long id) {

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        if (user.getRole() == UserEnum.ADMIN) {

            throw new InvalidRoleException(
                    "This role cannot be frozen"
            );

        } else if (user.getStatus() == StatusEnum.BLOCKED
                || user.getStatus() == StatusEnum.PENDING
                || user.getStatus() == StatusEnum.INACTIVE) {

            throw new InvalidRoleException(
                    "Your account status don't allow this operation"
            );
        }

        user.setStatus(StatusEnum.INACTIVE);

        UserEntity savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Override
    public String changePassword(Long id, ChangePasswordRequest request) {

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found!?")
                );

        if (passwordEncoder.matches(
                request.oldPassword(),
                user.getPassword()
        )) {

            user.setPassword(
                    passwordEncoder.encode(request.newPassword())
            );

            userRepository.save(user);

            refreshTokenRepository.findByUser_Id(user.getId())
                    .ifPresent(refreshTokenRepository::delete);

        } else {

            throw new InvalidCredentialsException(
                    "Old password is incorrect!"
            );
        }

        return "Password changed successfully!";
    }

    @Override
    @Transactional
    public String deleteUser(
            Long id,
            DeleteAccountPasswordConfirmRequest pass
    ) {

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found ????")
                );

        if (passwordEncoder.matches(
                pass.password(),
                user.getPassword()
        ) && user.getStatus() != StatusEnum.PENDING) {

            refreshTokenRepository.deleteUserById(id);
            userRepository.delete(user);

        } else {

            throw new InvalidCredentialsException(
                    "Password not correct!!!"
            );
        }

        return "This account deleted successfully";
    }

    private UserEntity getCurrentUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );
    }
}
