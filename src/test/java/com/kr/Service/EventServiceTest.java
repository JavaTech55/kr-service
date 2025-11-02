package com.kr.Service;

import com.kr.Dto.EventDto;
import com.kr.Entity.Event;
import com.kr.Repository.EventRepository;
import com.kr.Utility.EventNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    @Test
    void createEvent_Success() {
        Event event = createEvent();
        event.setId(1L);

        when(eventRepository.save(any(Event.class))).thenReturn(event);

        EventDto result = eventService.createEvent(createEventDto());

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Event", result.getTitle());
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void getEventById_Success() {
        Event event = createEvent();
        event.setId(1L);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        EventDto result = eventService.getEventById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Event", result.getTitle());
    }

    @Test
    void getEventById_NotFound() {
        when(eventRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class, () -> eventService.getEventById(1L));
    }

    @Test
    void getAllEvents_Success() {
        List<Event> events = Arrays.asList(createEvent(), createEvent());

        when(eventRepository.findAll()).thenReturn(events);

        List<EventDto> result = eventService.getAllEvents();

        assertEquals(2, result.size());
        verify(eventRepository).findAll();
    }

    @Test
    void updateEvent_Success() {
        Event existingEvent = createEvent();
        existingEvent.setId(1L);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(existingEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(existingEvent);

        EventDto updateDto = createEventDto();
        updateDto.setTitle("Updated Event");

        EventDto result = eventService.updateEvent(1L, updateDto);

        assertNotNull(result);
        assertEquals("Updated Event", result.getTitle());
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void updateEvent_NotFound() {
        when(eventRepository.findById(1L)).thenReturn(Optional.empty());

        EventDto updateDto = createEventDto();

        assertThrows(EventNotFoundException.class, () -> eventService.updateEvent(1L, updateDto));
    }

    @Test
    void deleteEvent_Success() {
        when(eventRepository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> eventService.deleteEvent(1L));

        verify(eventRepository).deleteById(1L);
    }

    @Test
    void deleteEvent_NotFound() {
        when(eventRepository.existsById(1L)).thenReturn(false);

        assertThrows(EventNotFoundException.class, () -> eventService.deleteEvent(1L));
    }

    private Event createEvent() {
        Event event = new Event();
        event.setTitle("Test Event");
        event.setDescription("Test Description");
        event.setEventDate(LocalDateTime.now().plusDays(1));
        event.setLocation("Test Location");
        return event;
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