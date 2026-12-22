package com.ideaworkshop.auth.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.security.AuthPrincipal;
import com.ideaworkshop.auth.user.Role;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AccountDeletionServiceTest {

    private static final String ID = "65f1a2b3c4d5e6f7a8b9c0d1";

    @Mock
    private UserRepository users;
    @Mock
    private MongoTemplate mongo;
    @Mock
    private PasswordEncoder encoder;
    @Mock
    private ApplicationEventPublisher events;

    private AccountDeletionService service;
    private User member;

    @BeforeEach
    void setUp() {
        service = new AccountDeletionService(users, mongo, encoder, events);
        member = new User("Test Member", "member@example.com", "hash");
        ReflectionTestUtils.setField(member, "id", ID);
    }

    private static AuthPrincipal principal() {
        return new AuthPrincipal(ID, Role.MEMBER, 0);
    }

    @Test
    void deletesTheAccountItsResetTokenAndPublishesTheEvent() {
        when(users.findById(ID)).thenReturn(Optional.of(member));
        when(encoder.matches("good-pass-1", "hash")).thenReturn(true);

        service.delete(principal(), new DeleteAccountRequest("good-pass-1", "delete"));

        verify(mongo).remove(any(Query.class), eq("password_reset_tokens"));
        verify(users).deleteById(ID);
        verify(events).publishEvent(new AccountDeleted(ID));
    }

    @Test
    void wrongPasswordIsRefusedAndNothingIsDeleted() {
        when(users.findById(ID)).thenReturn(Optional.of(member));
        when(encoder.matches("wrong-pass-1", "hash")).thenReturn(false);

        ApiException error = assertThrows(ApiException.class,
                () -> service.delete(principal(), new DeleteAccountRequest("wrong-pass-1", "DELETE")));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        assertEquals("Incorrect password.", error.getFieldErrors().get("password"));
        verify(users, never()).deleteById(anyString());
        verifyNoInteractions(mongo, events);
    }

    @Test
    void wrongConfirmationWordIsRefusedBeforeCheckingThePassword() {
        when(users.findById(ID)).thenReturn(Optional.of(member));

        ApiException error = assertThrows(ApiException.class,
                () -> service.delete(principal(), new DeleteAccountRequest("good-pass-1", "REMOVE")));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        assertEquals("Type DELETE to confirm.", error.getFieldErrors().get("confirmation"));
        verifyNoInteractions(encoder, mongo, events);
    }

    @Test
    void passwordLongerThanBcryptLimitIsRefusedWithoutHashing() {
        when(users.findById(ID)).thenReturn(Optional.of(member));

        ApiException error = assertThrows(ApiException.class,
                () -> service.delete(principal(), new DeleteAccountRequest("a".repeat(73), "DELETE")));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verifyNoInteractions(encoder);
    }

    @Test
    void administratorAccountsCannotBeDeletedThroughThisRoute() {
        ReflectionTestUtils.setField(member, "role", Role.ADMIN);
        when(users.findById(ID)).thenReturn(Optional.of(member));

        ApiException error = assertThrows(ApiException.class,
                () -> service.delete(new AuthPrincipal(ID, Role.ADMIN, 0),
                        new DeleteAccountRequest("good-pass-1", "DELETE")));

        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        verify(users, never()).deleteById(anyString());
    }

    @Test
    void guestsHaveNoAccountToDelete() {
        ApiException error = assertThrows(ApiException.class,
                () -> service.delete(AuthPrincipal.guest(), new DeleteAccountRequest("x", "DELETE")));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatus());
        verifyNoInteractions(users, mongo, encoder, events);
    }

    @Test
    void unknownAccountIsNotFound() {
        when(users.findById(ID)).thenReturn(Optional.empty());

        ApiException error = assertThrows(ApiException.class,
                () -> service.delete(principal(), new DeleteAccountRequest("good-pass-1", "DELETE")));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }
}
