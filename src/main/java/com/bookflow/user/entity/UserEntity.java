package com.bookflow.user.entity;

import com.bookflow.user.converter.PhonePrefixConverter;
import com.bookflow.user.enums.PhonePrefix;
import com.bookflow.user.enums.StatusEnum;
import com.bookflow.user.enums.UserEnum;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

import static jakarta.persistence.EnumType.STRING;
import static lombok.AccessLevel.PRIVATE;

@Entity
@Builder
@EqualsAndHashCode(of = "id")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "users")
@FieldDefaults(level = PRIVATE)
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    String firstName;

    String lastName;

    String profileImageUrl;

    String profileImagePublicId;

    String email;

    String password;

    String phoneNumber;

    @Convert(converter = PhonePrefixConverter.class)
    PhonePrefix phonePrefix;

    @Enumerated(STRING)
    UserEnum role;

    @Enumerated(STRING)
    StatusEnum status;

    @CreationTimestamp
    LocalDateTime createdAt;

    @UpdateTimestamp
    LocalDateTime updatedAt;


}
