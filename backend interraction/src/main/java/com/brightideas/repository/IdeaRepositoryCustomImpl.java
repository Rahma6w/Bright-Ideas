package com.brightideas.repository;

import com.brightideas.entity.Idea;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

public class IdeaRepositoryCustomImpl implements IdeaRepositoryCustom {

    private static final long REPLY_WEIGHT = 2;

    private final MongoTemplate mongo;

    public IdeaRepositoryCustomImpl(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public long countMatching(IdeaFilter filter) {
        return mongo.count(buildQuery(filter), Idea.class);
    }

    @Override
    public List<Idea> findMatching(IdeaFilter filter) {
        return mongo.find(buildQuery(filter), Idea.class);
    }

    @Override
    public List<Idea> findPage(IdeaFilter filter, Sort sort, int offset, int limit) {
        Query query = buildQuery(filter).with(sort).skip(offset).limit(limit);
        return mongo.find(query, Idea.class);
    }

    @Override
    public void incrementCounters(String ideaId, long fire, long ice, long replies) {
        Update update = new Update()
                .inc("fireCount", fire)
                .inc("iceCount", ice)
                .inc("replyCount", replies)
                .inc("engagement", fire + ice + REPLY_WEIGHT * replies);
        mongo.updateFirst(Query.query(Criteria.where("_id").is(ideaId)), update, Idea.class);
    }

    private Query buildQuery(IdeaFilter filter) {
        List<Criteria> all = new ArrayList<>();
        if (filter.category() != null) {
            all.add(Criteria.where("category").is(filter.category()));
        }
        if (filter.since() != null) {
            all.add(Criteria.where("createdAt").gte(filter.since()));
        }
        // Every word typed must appear in the search text.
        for (String word : filter.words()) {
            all.add(Criteria.where("searchText").regex(escapeRegex(word)));
        }
        Query query = new Query();
        if (!all.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(all));
        }
        return query;
    }

    private static String escapeRegex(String text) {
        return text.replaceAll("[\\\\^$.|?*+()\\[\\]{}]", "\\\\$0");
    }
}
