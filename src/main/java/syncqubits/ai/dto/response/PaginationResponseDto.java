package syncqubits.ai.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Pagination Response DTO - Universal pagination wrapper for all APIs")
public class PaginationResponseDto<T> {

    @Schema(description = "List of paginated items")
    private List<T> content;

    @Schema(description = "Current page number (0-indexed)", example = "0")
    private Integer pageNumber;

    @Schema(description = "Page size (number of items per page)", example = "10")
    private Integer pageSize;

    @Schema(description = "Total number of elements", example = "100")
    private Long totalElements;

    @Schema(description = "Total number of pages", example = "10")
    private Integer totalPages;

    @Schema(description = "Is this the first page", example = "true")
    private Boolean isFirst;

    @Schema(description = "Is this the last page", example = "false")
    private Boolean isLast;

    @Schema(description = "Has next page", example = "true")
    private Boolean hasNext;

    @Schema(description = "Has previous page", example = "false")
    private Boolean hasPrevious;

    public static <T> PaginationResponseDto<T> of(List<T> content, Integer pageNumber, Integer pageSize,
                                                    Long totalElements, Integer totalPages,
                                                    Boolean isFirst, Boolean isLast,
                                                    Boolean hasNext, Boolean hasPrevious) {
        return PaginationResponseDto.<T>builder()
                .content(content)
                .pageNumber(pageNumber)
                .pageSize(pageSize)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .isFirst(isFirst)
                .isLast(isLast)
                .hasNext(hasNext)
                .hasPrevious(hasPrevious)
                .build();
    }
}

