package serviceformations.apichatbot.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import serviceformations.apichatbot.dto.CourseDtos.CourseRequest;
import serviceformations.apichatbot.dto.CourseDtos.CourseResponse;
import serviceformations.apichatbot.exception.ResourceNotFoundException;
import serviceformations.apichatbot.services.ICourseService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private ICourseService courseService;

    @Test
    void createsACourseAndReturns201() throws Exception {
        when(courseService.create(any(CourseRequest.class)))
                .thenReturn(new CourseResponse(1L, "Docker", "Conteneurs", null, null));

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Docker", "description": "Conteneurs"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Docker"));
    }

    @Test
    void rejectsACourseWithoutTitle() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "  ", "description": "Sans titre"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").value("Le titre est obligatoire"));
        verify(courseService, never()).create(any());
    }

    @Test
    void returns404WhenTheCourseDoesNotExist() throws Exception {
        when(courseService.findById(42L)).thenThrow(new ResourceNotFoundException("Cours", 42L));

        mockMvc.perform(get("/api/courses/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Cours introuvable (id : 42)"));
    }
}
