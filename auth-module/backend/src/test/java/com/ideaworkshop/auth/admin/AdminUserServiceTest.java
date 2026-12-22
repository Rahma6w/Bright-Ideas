package com.ideaworkshop.auth.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.user.AccountStatus;
import com.ideaworkshop.auth.user.Role;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-19T10:00:00Z");

    @Mock
    private UserRepository users;
    @Mock
    private MongoTemplate mongo;

    private AdminUserService service;

    @BeforeEach
    void setUp() {
        service = new AdminUserService(users, mongo, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static User user(String id, Role role) {
        User user = new User("Name " + id, id + "@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", id);
        ReflectionTestUtils.setField(user, "role", role);
        return user;
    }

    @Test
    void suspendingAMemberSavesItAndClosesItsSessions() {
        User member = user("m1", Role.MEMBER);
        when(users.findById("m1")).thenReturn(Optional.of(member));

        AdminUserResponse response = service.suspend("admin1", "m1");

        assertEquals(AccountStatus.SUSPENDED, response.status());
        assertEquals(NOW, response.suspendedAt());
        // credentialsVersion augmente : c'est ce qui ferme les sessions ouvertes.
        assertEquals(1, member.getCredentialsVersion());
        verify(users).save(member);
    }

    @Test
    void suspendingTwiceChangesNothingTheSecondTime() {
        User member = user("m1", Role.MEMBER);
        member.suspend(NOW);
        when(users.findById("m1")).thenReturn(Optional.of(member));

        service.suspend("admin1", "m1");

        assertEquals(1, member.getCredentialsVersion());
        verify(users, never()).save(any());
    }

    @Test
    void anAdministratorCannotSuspendHimself() {
        when(users.findById("admin1")).thenReturn(Optional.of(user("admin1", Role.ADMIN)));

        ApiException error = assertThrows(ApiException.class, () -> service.suspend("admin1", "admin1"));

        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        verify(users, never()).save(any());
    }

    @Test
    void anotherAdministratorCannotBeSuspended() {
        when(users.findById("admin2")).thenReturn(Optional.of(user("admin2", Role.ADMIN)));

        ApiException error = assertThrows(ApiException.class, () -> service.suspend("admin1", "admin2"));

        assertEquals(HttpStatus.CONFLICT, error.getStatus());
    }

    @Test
    void unknownUserIsNotFound() {
        when(users.findById("nope")).thenReturn(Optional.empty());

        ApiException error = assertThrows(ApiException.class, () -> service.get("nope"));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }

    @Test
    void reactivatingASuspendedAccountMakesItActiveAgain() {
        User member = user("m1", Role.MEMBER);
        member.suspend(NOW);
        when(users.findById("m1")).thenReturn(Optional.of(member));

        AdminUserResponse response = service.reactivate("m1");

        assertEquals(AccountStatus.ACTIVE, response.status());
        assertNull(response.suspendedAt());
        verify(users).save(member);
    }

    @Test
    void reactivatingAnActiveAccountChangesNothing() {
        when(users.findById("m1")).thenReturn(Optional.of(user("m1", Role.MEMBER)));

        service.reactivate("m1");

        verify(users, never()).save(any());
    }

    @Test
    void searchClampsThePageParametersAndComputesTheTotalPages() {
        when(mongo.count(any(Query.class), eq(User.class))).thenReturn(120L);
        when(mongo.find(any(Query.class), eq(User.class))).thenReturn(List.of(user("m1", Role.MEMBER)));

        PageResponse<AdminUserResponse> page = service.search("jean", null, null, -3, 500);

        assertEquals(0, page.page());
        assertEquals(AdminUserService.MAX_PAGE_SIZE, page.size());
        assertEquals(120L, page.totalItems());
        assertEquals(3, page.totalPages());
        assertEquals(1, page.items().size());
    }
}
