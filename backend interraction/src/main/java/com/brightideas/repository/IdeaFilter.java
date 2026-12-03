package com.brightideas.repository;

import com.brightideas.entity.Category;
import java.time.Instant;
import java.util.List;

/** Feed filters applied by the database. Null category / since mean "no limit". */
public record IdeaFilter(Category category, Instant since, List<String> words) {}
