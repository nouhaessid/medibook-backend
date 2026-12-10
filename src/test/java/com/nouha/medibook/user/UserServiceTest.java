package com.nouha.medibook.user;

import com.nouha.medibook.exception.BadRequestException;
import com.nouha.medibook.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private static final String EMAIL = "nouha@example.com";
    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1)
                .firstname("Old")
                .lastname("Name")
                .email(EMAIL)
                .passwordHash("oldHash")
                .phoneNumber("11111111")
                .role(UserRole.PATIENT)
                .build();
    }

    @Test
    void getCurrentUser_whenUserDoesNotExist_shouldThrowResourceNotFoundException() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.getCurrentUser(EMAIL));
    }

    @Test
    void updateCurrentUser_whenUserDoesNotExist_shouldTrimNamesSetPhoneAndSave() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        userService.updateCurrentUser(EMAIL,
                new UpdateProfileRequest("  Nouha ", " Essid  ", "20123456"));

        assertEquals("Nouha",user.getFirstname());
        assertEquals("Essid", user.getLastname());
        assertEquals("20123456", user.getPhoneNumber());
        verify(userRepository).save(user);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void updateCurrentUser_whenUserDoesNotExist_withNoPhone(String phone) {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        userService.updateCurrentUser(EMAIL, new UpdateProfileRequest("Nouha", "Essid", phone));

        assertNull(user.getPhoneNumber());
        verify(userRepository).save(user);
    }

    @Test
    void updateCurrentUser_whenUserDoesNotExist_shouldThrowResourceNotFoundException() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.updateCurrentUser(EMAIL,
                        new UpdateProfileRequest("Nouha", "Essid", "20123456")));

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_withCorrectCurrentPassword_shouldSaveTheEncodedNewPassword() {

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "oldHash")).thenReturn(true);
        when(passwordEncoder.encode("newPass1")).thenReturn("newHash");

        userService.changePassword(EMAIL, new ChangePasswordRequest("oldPass", "newPass1"));

        assertEquals("newHash", user.getPasswordHash());
        verify(userRepository).save(user);
    }

    @Test
    void changePassword_withWrongCurrentPassword_shouldThrowAndNotSave() {

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "oldHash")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> userService.changePassword(EMAIL,
                new ChangePasswordRequest("wrong", "newPass1")));

        assertEquals("oldHash", user.getPasswordHash());
        verify(userRepository, never()).save(any());
    }

}