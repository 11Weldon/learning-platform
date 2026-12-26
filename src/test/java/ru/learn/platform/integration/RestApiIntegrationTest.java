package ru.learn.platform.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ru.learn.platform.entity.Role;

class RestApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void courseCrudThroughApi() throws Exception {
        TestData.Course course = data.course();
        String body = """
                {"title":"Новое имя","categoryId":%d,"teacherId":%d}
                """.formatted(course.categoryId(), course.teacherId());

        mvc.perform(get("/api/courses/{id}", course.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modules[0].lessons[0].title").value("Урок 1"));
        mvc.perform(json(put("/api/courses/{id}", course.id()), body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Новое имя"));
        mvc.perform(delete("/api/courses/{id}", course.id())).andExpect(status().isNoContent());
        mvc.perform(get("/api/courses/{id}", course.id())).andExpect(status().isNotFound());
    }

    @Test
    void enrollReturns201ThenConflict() throws Exception {
        TestData.Course course = data.course();
        Long student = data.user(Role.STUDENT);
        String url = "/api/courses/" + course.id() + "/enroll?user=" + student;

        mvc.perform(post(url)).andExpect(status().isCreated());
        mvc.perform(post(url)).andExpect(status().isConflict());
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(delete(url)).andExpect(status().isNotFound());
    }

    @Test
    void invalidBodyReturns400WithFieldErrors() throws Exception {
        mvc.perform(json(post("/api/users"), "{\"name\":\"\",\"email\":\"не-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.role").exists());
    }

    @Test
    void malformedInputReturns400() throws Exception {
        mvc.perform(json(post("/api/users"), "{oops")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/users/abc")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/courses/1/enroll")).andExpect(status().isBadRequest());
    }

    @Test
    void unknownResourceReturns404() throws Exception {
        mvc.perform(get("/api/users/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/no-such-endpoint")).andExpect(status().isNotFound());
    }

    @Test
    void studentCannotTeachCourse() throws Exception {
        String body = """
                {"title":"Курс","categoryId":%d,"teacherId":%d}
                """.formatted(data.category(), data.user(Role.STUDENT));

        mvc.perform(json(post("/api/courses"), body)).andExpect(status().isBadRequest());
    }

    @Test
    void profileIsCreatedAndUpdated() throws Exception {
        Long user = data.user(Role.STUDENT);

        mvc.perform(json(put("/api/users/{id}/profile", user), "{\"bio\":\"первое\"}")).andExpect(status().isOk());
        mvc.perform(json(put("/api/users/{id}/profile", user), "{\"bio\":\"второе\"}")).andExpect(status().isOk());
        mvc.perform(get("/api/users/{id}/profile", user)).andExpect(jsonPath("$.bio").value("второе"));
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
