package com.brightideas.service;

/* Bright Ideas — Service métier (TeamSpaceService) implémentant les règles applicatives et validations. */
import com.brightideas.dto.*;
import com.brightideas.entity.Conversation;
import com.brightideas.entity.Post;
import com.brightideas.entity.Realisation;
import com.brightideas.entity.TeamItem;
import com.brightideas.entity.TeamNote;
import com.brightideas.repository.ConversationRepository;
import com.brightideas.repository.PostRepository;
import com.brightideas.repository.RealisationRepository;
import com.brightideas.repository.TeamItemRepository;
import com.brightideas.repository.TeamNoteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

/**
 * The team space of an idea that is being built with a team: a whiteboard of sticky notes, a task board and shared notes.
 * Only the idea's author and the members of its team conversation may open it.
 */
@Service
/** Définition de class TeamSpaceService. */
public class TeamSpaceService {
    private static final int MAX_ITEMS = 200;
    private final RealisationRepository realisations; private final ConversationRepository conversations; private final PostRepository posts;
    private final TeamItemRepository items; private final TeamNoteRepository notes; private final UserService users;

    public TeamSpaceService(RealisationRepository realisations, ConversationRepository conversations, PostRepository posts,
                            TeamItemRepository items, TeamNoteRepository notes, UserService users) {
        this.realisations = realisations; this.conversations = conversations; this.posts = posts;
        this.items = items; this.notes = notes; this.users = users;
    }

    /** The teams the member leads or belongs to. */
    public List<TeamSummary> teams(String userId) {
        Map<String, Realisation> mine = new LinkedHashMap<>();
        realisations.findByOwnerId(userId).forEach(r -> mine.put(r.getPostId(), r));
        List<String> conversationIds = conversations.findByParticipantIdsOrderByLastMessageAtDesc(userId).stream().map(Conversation::getConversationId).toList();
        if (!conversationIds.isEmpty()) realisations.findByConversationIdIn(conversationIds).forEach(r -> mine.put(r.getPostId(), r));
        Map<String, Post> titles = new HashMap<>();
        posts.findAllById(mine.keySet()).forEach(p -> titles.put(p.getPostId(), p));
        List<TeamSummary> result = new ArrayList<>();
        for (Realisation r : mine.values()) {
            Post post = titles.get(r.getPostId());
            if (post == null) continue;
            int count = conversations.findById(r.getConversationId()).map(c -> c.getParticipantIds().size()).orElse(1);
            result.add(new TeamSummary(r.getPostId(), post.getTitle(), r.getStatus().name(), r.getConversationId(), count, r.getOwnerId().equals(userId)));
        }
        result.sort(Comparator.comparing(TeamSummary::status).thenComparing(TeamSummary::title));
        return result;
    }

    /** Méthode space : exécute cette opération métier. */
    public TeamSpaceResponse space(String postId, String userId) {
        Realisation team = access(postId, userId);
        Conversation conversation = conversations.findById(team.getConversationId()).orElseThrow(this::notFound);
        Set<String> memberIds = new LinkedHashSet<>(conversation.getParticipantIds());
        memberIds.add(team.getOwnerId());
        Map<String, UserSummary> summaries = users.summaries(memberIds);
        List<UserSummary> members = memberIds.stream().map(summaries::get).toList();
        String title = posts.findById(postId).map(Post::getTitle).orElse("Idea");
        TeamNote note = notes.findById(postId).orElse(null);
        return new TeamSpaceResponse(postId, title, team.getStatus().name(), team.getConversationId(), team.getOwnerId(), members,
            items.findByPostIdOrderByCreatedAtAsc(postId).stream().map(TeamItemResponse::from).toList(),
            note == null ? "" : note.getContent(), note == null ? null : Times.instant(note.getUpdatedAt()));
    }

    /** Méthode add : exécute cette opération métier. */
    public TeamItemResponse add(String postId, String userId, TeamItemRequest request) {
        access(postId, userId);
        if (request.kind() == null || request.text() == null || request.text().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Write something first.");
        if (items.countByPostId(postId) >= MAX_ITEMS)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This team space is full. Delete a few items first.");
        TeamItem item = new TeamItem(postId, request.kind(), request.text().trim(), request.color(),
            request.x() == null ? 20 : request.x(), request.y() == null ? 20 : request.y(), request.column(), userId);
        return TeamItemResponse.from(items.save(item));
    }

    /** Méthode edit : exécute cette opération métier. */
    public TeamItemResponse edit(String postId, String itemId, String userId, TeamItemRequest request) {
        access(postId, userId);
        TeamItem item = items.findById(itemId).filter(i -> i.getPostId().equals(postId)).orElseThrow(this::notFound);
        String text = request.text() == null ? null : request.text().trim();
        if (text != null && text.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Write something first.");
        item.edit(text, request.color(), request.x(), request.y(), request.column());
        return TeamItemResponse.from(items.save(item));
    }

    /** Méthode delete : exécute cette opération métier. */
    public void delete(String postId, String itemId, String userId) {
        access(postId, userId);
        items.findById(itemId).filter(i -> i.getPostId().equals(postId)).ifPresent(items::delete);
    }

    /** Méthode saveNote : exécute cette opération métier. */
    public void saveNote(String postId, String userId, String content) {
        access(postId, userId);
        TeamNote note = notes.findById(postId).orElseGet(() -> new TeamNote(postId));
        note.write(content == null ? "" : content, userId);
        notes.save(note);
    }

    /** Only the leader (the author of the idea) can change the status back to "in progress". */
    public void reopen(String postId, String userId) {
        Realisation team = leaderAccess(postId, userId);
        team.reopen();
        realisations.save(team);
    }

    /** Only the leader can delete the team space: its team, board and notes. The idea itself and the group chat stay. */
    public void deleteSpace(String postId, String userId) {
        Realisation team = leaderAccess(postId, userId);
        items.deleteByPostId(postId);
        notes.deleteById(postId);
        realisations.delete(team);
    }

    /** Méthode leaderAccess : exécute cette opération métier. */
    private Realisation leaderAccess(String postId, String userId) {
        Realisation team = access(postId, userId);
        if (!team.getOwnerId().equals(userId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the team leader can do this.");
        return team;
    }

    /** The same "not found" for a missing team and for a team the member is not in, so ids cannot be probed. */
    private Realisation access(String postId, String userId) {
        Realisation team = realisations.findByPostId(postId).orElseThrow(this::notFound);
        boolean allowed = team.getOwnerId().equals(userId)
            || conversations.findById(team.getConversationId()).filter(c -> c.includes(userId)).isPresent();
        if (!allowed) throw notFound();
        return team;
    }
    private ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found."); }
}
