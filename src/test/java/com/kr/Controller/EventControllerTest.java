package com.kr.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kr.Dto.EventDto;
import com.kr.Service.EventService;
import com.kr.Utility.EventNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventService eventService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createEvent_Success() throws Exception {
        EventDto eventDto = createEventDto();
        eventDto.setId(1L);

        when(eventService.createEvent(any(EventDto.class))).thenReturn(eventDto);

        mockMvc.perform(post("/api/v1/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Event"));
    }

    @Test
    void createEvent_ValidationError() throws Exception {
        EventDto eventDto = new EventDto();
        eventDto.setTitle("");

        mockMvc.perform(post("/api/v1/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getEvent_Success() throws Exception {
        EventDto eventDto = createEventDto();
        eventDto.setId(1L);

        when(eventService.getEventById(1L)).thenReturn(eventDto);

        mockMvc.perform(get("/api/v1/events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Event"));
    }

    @Test
    void getEvent_NotFound() throws Exception {
        when(eventService.getEventById(1L)).thenThrow(new EventNotFoundException("Event not found"));

        mockMvc.perform(get("/api/v1/events/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllEvents_Success() throws Exception {
        List<EventDto> events = Arrays.asList(createEventDto(), createEventDto());

        when(eventService.getAllEvents()).thenReturn(events);

        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updateEvent_Success() throws Exception {
        EventDto eventDto = createEventDto();
        eventDto.setId(1L);

        when(eventService.updateEvent(eq(1L), any(EventDto.class))).thenReturn(eventDto);

        mockMvc.perform(put("/api/v1/events/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void updateEvent_NotFound() throws Exception {
        EventDto eventDto = createEventDto();

        when(eventService.updateEvent(eq(1L), any(EventDto.class)))
                .thenThrow(new EventNotFoundException("Event not found"));

        mockMvc.perform(put("/api/v1/events/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteEvent_Success() throws Exception {
        mockMvc.perform(delete("/api/v1/events/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteEvent_NotFound() throws Exception {
        doThrow(new EventNotFoundException("Event not found")).when(eventService).deleteEvent(1L);

        mockMvc.perform(delete("/api/v1/events/1"))
                .andExpect(status().isNotFound());
    }

    private EventDto createEventDto() {
        EventDto eventDto = new EventDto();
        eventDto.setTitle("Test Event");
        eventDto.setDescription("Test Description");
        eventDto.setEventDate(LocalDateTime.now().plusDays(1));
        eventDto.setLocation("Test Location");
        return eventDto;
    }
}