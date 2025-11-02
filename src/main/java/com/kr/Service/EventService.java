package com.kr.Service;

import com.kr.Dto.EventDto;
import com.kr.Entity.Event;
import com.kr.Repository.EventRepository;
import com.kr.Utility.EventMapper;
import com.kr.Utility.EventNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class EventService {
    
    private final EventRepository eventRepository;
    
    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }
    
    public EventDto createEvent(EventDto eventDto) {
        log.info("Creating event with title: {}", eventDto.getTitle());
        Event event = EventMapper.mapToEntity(eventDto);
        Event savedEvent = eventRepository.save(event);
        log.info("Event created successfully with id: {}", savedEvent.getId());
        return EventMapper.mapToDto(savedEvent);
    }
    
    public EventDto updateEvent(Long id, EventDto eventDto) {
        log.info("Updating event with id: {}", id);
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Event not found with id: {}", id);
                    return new EventNotFoundException("Event not found with id: " + id);
                });
        event.setTitle(eventDto.getTitle());
        event.setDescription(eventDto.getDescription());
        event.setEventDate(eventDto.getEventDate());
        event.setLocation(eventDto.getLocation());
        Event updatedEvent = eventRepository.save(event);
        log.info("Event updated successfully with id: {}", id);
        return EventMapper.mapToDto(updatedEvent);
    }
    
    public EventDto getEventById(Long id) {
        log.info("Fetching event with id: {}", id);
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Event not found with id: {}", id);
                    return new EventNotFoundException("Event not found with id: " + id);
                });
        log.debug("Event found: {}", event.getTitle());
        return EventMapper.mapToDto(event);
    }
    
    public List<EventDto> getAllEvents() {
        log.info("Fetching all events");
        List<EventDto> events = eventRepository.findAll().stream()
                .map(EventMapper::mapToDto)
                .collect(Collectors.toList());
        log.info("Found {} events", events.size());
        return events;
    }
    
    public void deleteEvent(Long id) {
        log.info("Deleting event with id: {}", id);
        if (!eventRepository.existsById(id)) {
            log.error("Event not found for deletion with id: {}", id);
            throw new EventNotFoundException("Event not found with id: " + id);
        }
        eventRepository.deleteById(id);
        log.info("Event deleted successfully with id: {}", id);
    }

}