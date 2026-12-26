package ru.learn.platform.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learn.platform.dto.CatalogDtos.CategoryRequest;
import ru.learn.platform.dto.CatalogDtos.CategoryResponse;
import ru.learn.platform.dto.CatalogDtos.TagRequest;
import ru.learn.platform.dto.CatalogDtos.TagResponse;
import ru.learn.platform.entity.Category;
import ru.learn.platform.entity.Course;
import ru.learn.platform.entity.Tag;
import ru.learn.platform.exception.ConflictException;
import ru.learn.platform.repository.CategoryRepository;
import ru.learn.platform.repository.CourseRepository;
import ru.learn.platform.repository.TagRepository;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final CategoryRepository categories;
    private final TagRepository tags;
    private final CourseRepository courses;

    public CatalogService(CategoryRepository categories,
            TagRepository tags,
            CourseRepository courses) {
        this.categories = categories;
        this.tags = tags;
        this.courses = courses;
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        ensureCategoryNameFree(request.name());
        return CategoryResponse.from(categories.save(new Category(request.name())));
    }

    public List<CategoryResponse> listCategories() {
        return categories.findAll().stream().map(CategoryResponse::from).toList();
    }

    public CategoryResponse getCategory(Long id) {
        return CategoryResponse.from(Lookup.require(categories, id, "Категория"));
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = Lookup.require(categories, id, "Категория");
        if (!category.getName().equalsIgnoreCase(request.name())) {
            ensureCategoryNameFree(request.name());
        }
        category.setName(request.name());
        return CategoryResponse.from(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = Lookup.require(categories, id, "Категория");
        if (courses.existsByCategoryId(id)) {
            throw new ConflictException("Нельзя удалить категорию, в которой есть курсы");
        }
        categories.delete(category);
    }

    @Transactional
    public TagResponse createTag(TagRequest request) {
        ensureTagNameFree(request.name());
        return TagResponse.from(tags.save(new Tag(request.name())));
    }

    public List<TagResponse> listTags() {
        return tags.findAll().stream().map(TagResponse::from).toList();
    }

    @Transactional
    public TagResponse updateTag(Long id, TagRequest request) {
        Tag tag = Lookup.require(tags, id, "Тег");
        if (!tag.getName().equalsIgnoreCase(request.name())) {
            ensureTagNameFree(request.name());
        }
        tag.setName(request.name());
        return TagResponse.from(tag);
    }

    /** Владелец связи ManyToMany — Course, поэтому перед удалением тег убирается из курсов. */
    @Transactional
    public void deleteTag(Long id) {
        Tag tag = Lookup.require(tags, id, "Тег");
        for (Course course : new ArrayList<>(tag.getCourses())) {
            course.getTags().remove(tag);
        }
        tags.delete(tag);
    }

    private void ensureCategoryNameFree(String name) {
        if (categories.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Категория уже существует: " + name);
        }
    }

    private void ensureTagNameFree(String name) {
        if (tags.findByNameIgnoreCase(name).isPresent()) {
            throw new ConflictException("Тег уже существует: " + name);
        }
    }
}
