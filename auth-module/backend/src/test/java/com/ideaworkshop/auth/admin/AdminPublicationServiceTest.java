package com.ideaworkshop.auth.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import com.mongodb.client.result.UpdateResult;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AdminPublicationServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-21T10:00:00Z");
    private static final String ID = "65f1a2b3c4d5e6f7a8b9c0d1";
    private static final String AUTHOR = "75f1a2b3c4d5e6f7a8b9c0d2";

    @Mock
    private MongoTemplate mongo;
    @Mock
    private UserRepository users;

    private AdminPublicationService service;

    @BeforeEach
    void setUp() {
        service = new AdminPublicationService(mongo, users, Clock.fixed(NOW, ZoneOffset.UTC), "posts");
    }

    private static Document publication(boolean hidden) {
        Document document = new Document("_id", ID)
                .append("title", "A park bench")
                .append("description", "x".repeat(300))
                .append("category", "Community")
                .append("visibility", "PUBLIC")
                .append("author_id", AUTHOR)
                .append("created_at", Date.from(Instant.parse("2026-12-01T10:00:00Z")));
        if (hidden) {
            document.append("hidden", true).append("hidden_at", Date.from(Instant.parse("2026-12-10T10:00:00Z")));
        }
        return document;
    }

    private void authorExists() {
        User author = new User("Alex Morgan", "alex@example.com", "hash");
        ReflectionTestUtils.setField(author, "id", AUTHOR);
        when(users.findAllById(any())).thenReturn(List.of(author));
    }

    @Test
    void listShowsAnExcerptTheAuthorNameAndTheModerationState() {
        when(mongo.count(any(Query.class), eq("posts"))).thenReturn(1L);
        when(mongo.find(any(Query.class), eq(Document.class), eq("posts"))).thenReturn(List.of(publication(false)));
        authorExists();

        PageResponse<AdminPublicationResponse> page = service.search(null, null, null, null, 0, 20);

        AdminPublicationResponse item = page.items().get(0);
        assertEquals("A park bench", item.title());
        assertEquals("Alex Morgan", item.authorName());
        assertEquals(AUTHOR, item.authorId());
        assertEquals(AdminPublicationService.EXCERPT_LENGTH + 1, item.description().length());
        assertFalse(item.hidden());
        assertEquals(Instant.parse("2026-12-01T10:00:00Z"), item.createdAt());
        assertEquals(1, page.totalPages());
    }

    @Test
    void listClampsThePageParameters() {
        when(mongo.count(any(Query.class), eq("posts"))).thenReturn(120L);
        when(mongo.find(any(Query.class), eq(Document.class), eq("posts"))).thenReturn(List.of());

        PageResponse<AdminPublicationResponse> page = service.search("park", "Community", "PUBLIC",
                PublicationStatus.HIDDEN, -2, 900);

        assertEquals(0, page.page());
        assertEquals(AdminPublicationService.MAX_PAGE_SIZE, page.size());
        assertEquals(3, page.totalPages());
    }

    @Test
    void detailShowsTheFullDescriptionAndKeepsAnUnknownAuthorEmpty() {
        when(mongo.findOne(any(Query.class), eq(Document.class), eq("posts"))).thenReturn(publication(false));
        when(users.findAllById(any())).thenReturn(List.of());

        AdminPublicationResponse detail = service.get(ID);

        assertEquals(300, detail.description().length());
        assertNull(detail.authorName());
        assertEquals(AUTHOR, detail.authorId());
    }

    @Test
    void unknownPublicationIsNotFound() {
        when(mongo.findOne(any(Query.class), eq(Document.class), eq("posts"))).thenReturn(null);

        ApiException error = assertThrows(ApiException.class, () -> service.get(ID));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }

    @Test
    void hidingWritesOnlyTheModerationFields() {
        when(mongo.findOne(any(Query.class), eq(Document.class), eq("posts")))
                .thenReturn(publication(false), publication(true));
        when(mongo.updateFirst(any(Query.class), any(Update.class), eq("posts")))
                .thenReturn(UpdateResult.acknowledged(1L, 1L, null));
        when(users.findAllById(any())).thenReturn(List.of());

        AdminPublicationResponse result = service.hide("admin1", ID);

        ArgumentCaptor<Update> update = ArgumentCaptor.forClass(Update.class);
        verify(mongo).updateFirst(any(Query.class), update.capture(), eq("posts"));
        Document set = (Document) update.getValue().getUpdateObject().get("$set");
        assertEquals(true, set.get("hidden"));
        assertEquals("admin1", set.get("hidden_by"));
        assertEquals(Date.from(NOW), set.get("hidden_at"));
        // Le propriétaire et le contenu ne sont jamais touchés.
        assertEquals(3, set.size());
        assertTrue(result.hidden());
    }

    @Test
    void hidingAnAlreadyHiddenPublicationChangesNothing() {
        when(mongo.findOne(any(Query.class), eq(Document.class), eq("posts"))).thenReturn(publication(true));
        when(users.findAllById(any())).thenReturn(List.of());

        service.hide("admin1", ID);

        verify(mongo, never()).updateFirst(any(Query.class), any(Update.class), eq("posts"));
    }

    @Test
    void restoringRemovesTheModerationFields() {
        when(mongo.findOne(any(Query.class), eq(Document.class), eq("posts")))
                .thenReturn(publication(true), publication(false));
        when(mongo.updateFirst(any(Query.class), any(Update.class), eq("posts")))
                .thenReturn(UpdateResult.acknowledged(1L, 1L, null));
        when(users.findAllById(any())).thenReturn(List.of());

        AdminPublicationResponse result = service.restore(ID);

        ArgumentCaptor<Update> update = ArgumentCaptor.forClass(Update.class);
        verify(mongo).updateFirst(any(Query.class), update.capture(), eq("posts"));
        Document object = update.getValue().getUpdateObject();
        assertEquals(false, ((Document) object.get("$set")).get("hidden"));
        assertTrue(((Document) object.get("$unset")).containsKey("hidden_at"));
        assertTrue(((Document) object.get("$unset")).containsKey("hidden_by"));
        assertFalse(result.hidden());
    }

    @Test
    void restoringAVisiblePublicationChangesNothing() {
        when(mongo.findOne(any(Query.class), eq(Document.class), eq("posts"))).thenReturn(publication(false));
        when(users.findAllById(any())).thenReturn(List.of());

        service.restore(ID);

        verify(mongo, never()).updateFirst(any(Query.class), any(Update.class), eq("posts"));
    }

    @Test
    void categoriesAreSortedAndWithoutBlanks() {
        when(mongo.findDistinct(any(Query.class), eq("category"), eq("posts"), eq(String.class)))
                .thenReturn(java.util.Arrays.asList("Tech", null, "", "Community"));

        assertEquals(List.of("Community", "Tech"), service.categories());
    }
}
