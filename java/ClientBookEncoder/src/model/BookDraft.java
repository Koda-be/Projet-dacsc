package model;

import java.math.BigDecimal;

/** Book data before the server assigns its ID. */
public record BookDraft(int authorId, int subjectId, int pageCount, int stockQuantity,
                        BigDecimal price, int publishYear, String title, String isbn) {
}
