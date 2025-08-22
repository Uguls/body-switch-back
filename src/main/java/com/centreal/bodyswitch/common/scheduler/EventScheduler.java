package com.centreal.bodyswitch.common.scheduler;

import com.centreal.bodyswitch.domain.event.constants.EventStatus;
import com.centreal.bodyswitch.domain.event.entity.Event;
import com.centreal.bodyswitch.domain.event.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class EventScheduler {

    private final EventRepository eventRepository;

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void checkStatus() {
        LocalDate now = LocalDate.now();

        List<Event> eventList = eventRepository.findUpComingAndProcessingEvent();
        for (Event event : eventList) {

            // 이벤트 종료
            if (event.getEndDate().isBefore(now) && event.getStatus() == EventStatus.IN_PROGRESS) {
                event.updateStatus(EventStatus.EXPIRED);
            }
            
            // 이벤트 시작
            if (event.getStartDate().isAfter(now)  && event.getStatus() == EventStatus.UPCOMING) {
                event.updateStatus(EventStatus.IN_PROGRESS);
            }
        }
    }

}
