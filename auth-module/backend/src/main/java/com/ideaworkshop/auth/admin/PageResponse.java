package com.ideaworkshop.auth.admin;

import java.util.List;

/** Une page de résultats, avec de quoi afficher « page 2 sur 5 ». */
public record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {
}
