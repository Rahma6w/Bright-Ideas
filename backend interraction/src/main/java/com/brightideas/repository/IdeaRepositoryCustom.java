package com.brightideas.repository;

import com.brightideas.entity.Idea;
import java.util.List;
import org.springframework.data.domain.Sort;

public interface IdeaRepositoryCustom {

    long countMatching(IdeaFilter filter);

    /** All matches, unsorted. Used by the "hot" ranking, which is computed in memory. */
    List<Idea> findMatching(IdeaFilter filter);

    List<Idea> findPage(IdeaFilter filter, Sort sort, int offset, int limit);

    /** Atomic counter update; engagement is kept in step (fire + ice + 2 x replies). */
    void incrementCounters(String ideaId, long fire, long ice, long replies);
}
