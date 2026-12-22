package com.ideaworkshop.auth.admin;

import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import com.mongodb.client.result.UpdateResult;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.StreamSupport;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * Modération des publications : liste, recherche, détail, masquer, rétablir.
 * Les publications sont lues comme des documents génériques (voir PublicationFields).
 */
@Service
public class AdminPublicationService {

    static final int MAX_PAGE_SIZE = 50;
    static final int EXCERPT_LENGTH = 160;

    private final MongoTemplate mongo;
    private final UserRepository users;
    private final Clock clock;
    private final String collection;

    public AdminPublicationService(MongoTemplate mongo, UserRepository users, Clock clock,
                                   @Value("${app.admin.publications-collection:posts}") String collection) {
        this.mongo = mongo;
        this.users = users;
        this.clock = clock;
        this.collection = collection;
    }

    public PageResponse<AdminPublicationResponse> search(String text, String category, String visibility,
                                                         PublicationStatus status, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        Query filter = new Query();
        if (text != null && !text.isBlank()) {
            String pattern = SearchText.escape(text);
            filter.addCriteria(new Criteria().orOperator(
                    Criteria.where(PublicationFields.TITLE).regex(pattern, "i"),
                    Criteria.where(PublicationFields.DESCRIPTION).regex(pattern, "i")));
        }
        if (category != null && !category.isBlank()) {
            filter.addCriteria(Criteria.where(PublicationFields.CATEGORY).is(category.trim()));
        }
        if (visibility != null && !visibility.isBlank()) {
            filter.addCriteria(Criteria.where(PublicationFields.VISIBILITY).is(visibility.trim()));
        }
        if (status == PublicationStatus.HIDDEN) {
            filter.addCriteria(Criteria.where(PublicationFields.HIDDEN).is(true));
        } else if (status == PublicationStatus.VISIBLE) {
            // Une publication sans champ hidden n'a jamais été modérée : elle est visible.
            filter.addCriteria(Criteria.where(PublicationFields.HIDDEN).ne(true));
        }

        long total = mongo.count(Query.of(filter).limit(-1).skip(-1), collection);
        List<Document> documents = mongo.find(
                Query.of(filter).with(PageRequest.of(safePage, safeSize,
                        Sort.by(Sort.Direction.DESC, PublicationFields.CREATED_AT)
                                .and(Sort.by(PublicationFields.ID)))),
                Document.class, collection);

        Map<String, String> authors = authorNames(documents);
        List<AdminPublicationResponse> items = documents.stream()
                .map(document -> toResponse(document, authors, false)).toList();
        int totalPages = (int) Math.ceil((double) total / safeSize);
        return new PageResponse<>(items, safePage, safeSize, total, totalPages);
    }

    public List<String> categories() {
        return mongo.findDistinct(new Query(), PublicationFields.CATEGORY, collection, String.class).stream()
                .filter(Objects::nonNull).filter(category -> !category.isBlank()).sorted().toList();
    }

    public AdminPublicationResponse get(String id) {
        Document document = find(id);
        return toResponse(document, authorNames(List.of(document)), true);
    }

    public AdminPublicationResponse hide(String adminId, String id) {
        Document document = find(id);
        if (!isHidden(document)) {
            update(id, new Update()
                    .set(PublicationFields.HIDDEN, true)
                    .set(PublicationFields.HIDDEN_AT, Date.from(clock.instant()))
                    .set(PublicationFields.HIDDEN_BY, adminId));
        }
        return get(id);
    }

    public AdminPublicationResponse restore(String id) {
        Document document = find(id);
        if (isHidden(document)) {
            update(id, new Update()
                    .set(PublicationFields.HIDDEN, false)
                    .unset(PublicationFields.HIDDEN_AT)
                    .unset(PublicationFields.HIDDEN_BY));
        }
        return get(id);
    }

    private Document find(String id) {
        Document document = mongo.findOne(
                Query.query(Criteria.where(PublicationFields.ID).in(IdForms.of(id))), Document.class, collection);
        if (document == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Publication not found.");
        }
        return document;
    }

    private void update(String id, Update update) {
        UpdateResult result = mongo.updateFirst(
                Query.query(Criteria.where(PublicationFields.ID).in(IdForms.of(id))), update, collection);
        if (result.getMatchedCount() == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Publication not found.");
        }
    }

    private static boolean isHidden(Document document) {
        return Boolean.TRUE.equals(document.get(PublicationFields.HIDDEN));
    }

    /** Noms des auteurs, en une seule requête pour toute la page. */
    private Map<String, String> authorNames(List<Document> documents) {
        List<String> ids = documents.stream()
                .map(document -> document.get(PublicationFields.AUTHOR_ID))
                .filter(Objects::nonNull).map(String::valueOf).distinct().toList();
        Map<String, String> names = new HashMap<>();
        if (!ids.isEmpty()) {
            for (User user : StreamSupport.stream(users.findAllById(ids).spliterator(), false).toList()) {
                names.put(user.getId(), user.getFullName());
            }
        }
        return names;
    }

    private AdminPublicationResponse toResponse(Document document, Map<String, String> authors, boolean full) {
        Object authorValue = document.get(PublicationFields.AUTHOR_ID);
        String authorId = authorValue == null ? null : String.valueOf(authorValue);
        String description = text(document, PublicationFields.DESCRIPTION);
        return new AdminPublicationResponse(
                String.valueOf(document.get(PublicationFields.ID)),
                text(document, PublicationFields.TITLE),
                full ? description : Excerpt.of(description, EXCERPT_LENGTH),
                text(document, PublicationFields.CATEGORY),
                text(document, PublicationFields.VISIBILITY),
                authorId,
                authorId == null ? null : authors.get(authorId),
                instant(document.get(PublicationFields.CREATED_AT)),
                instant(document.get(PublicationFields.UPDATED_AT)),
                isHidden(document),
                instant(document.get(PublicationFields.HIDDEN_AT)));
    }

    /** Lit un champ comme texte, quel que soit son type : le modèle de l'autre module peut différer. */
    private static String text(Document document, String field) {
        Object value = document.get(field);
        return value == null ? null : String.valueOf(value);
    }

    private static Instant instant(Object value) {
        if (value instanceof Date date) {
            return date.toInstant();
        }
        if (value instanceof Instant instant) {
            return instant;
        }
        return null;
    }
}
