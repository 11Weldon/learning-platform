package ru.learn.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.learn.platform.entity.Category;
import ru.learn.platform.entity.Tag;

public final class CatalogDtos {

    private CatalogDtos() {
    }

    public record CategoryRequest(@NotBlank @Size(max = 100) String name) {
    }

    public record CategoryResponse(Long id, String name) {

        public static CategoryResponse from(Category category) {
            return new CategoryResponse(category.getId(), category.getName());
        }
    }

    public record TagRequest(@NotBlank @Size(max = 50) String name) {
    }

    public record TagResponse(Long id, String name) {

        public static TagResponse from(Tag tag) {
            return new TagResponse(tag.getId(), tag.getName());
        }
    }
}
