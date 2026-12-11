package com.example.demo.service;
import com.example.demo.model.Activity;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
/**
 * Builds a month-based calendar view from saved and suggested activities,
 * grouping events by date, avoiding duplicate suggestions, and generating
 * full-week cells and month navigation values.
 */
@Component
public class CalendarGridBuilder {
    /**
     * Wraps an activity for calendar display and indicates whether it is a
     * suggested rather than saved event.
     */
    public record CalendarEvent(Activity activity, boolean suggested) {
        public Long getActivityId(){ return activity.getActivityId(); }
        public String getTitle(){ return activity.getTitle(); }
        public boolean isSuggested(){ return suggested; }
    }
    /**
     * Represents a calendar grid cell containing its date, current-month and today
     * indicators, and associated events.
     */
    public record Day(LocalDate date, boolean currentMonth, boolean today, List<CalendarEvent> events) {
        public int getNumber(){return date.getDayOfMonth();}
        public boolean isCurrentMonth(){return currentMonth;}
        public boolean isToday(){return today;}
        public List<CalendarEvent> getEvents(){return events;}
    }
    /**
     * Represents a complete monthly calendar view, including its display title,
     * month navigation values, and ordered day cells.
     */
    public record Grid(String title,String previous,String next,String current,List<Day> days) {
        public String getTitle(){return title;}
        public String getPrevious(){return previous;}
        public String getNext(){return next;}
        public String getCurrent(){return current;}
        public List<Day> getDays(){return days;}
    }
    public Grid build(String month,List<Activity> chosen,List<Activity> suggestions){
        YearMonth ym;
        try {ym=(month==null||month.isBlank())?YearMonth.now():YearMonth.parse(month);}
        catch(java.time.format.DateTimeParseException ex){ym=YearMonth.now();}
        Map<LocalDate,List<CalendarEvent>> byDate=new HashMap<>();
        for(Activity a:chosen) add(byDate,a,false);
        Set<Long> saved=chosen.stream().map(Activity::getActivityId).collect(Collectors.toSet());
        for(Activity a:suggestions)if(!saved.contains(a.getActivityId()))add(byDate,a,true);
        LocalDate first=ym.atDay(1);
        LocalDate start=first.minusDays(first.getDayOfWeek().getValue()-1);
        // Always show full weeks; 35 or 42 slots as needed.
        int weeks=(first.getDayOfWeek().getValue()-1+ym.lengthOfMonth()+6)/7;
        List<Day> cells=new ArrayList<>();
        for(int i=0;i<weeks*7;i++){
            LocalDate date=start.plusDays(i);
            cells.add(new Day(date,YearMonth.from(date).equals(ym),date.equals(LocalDate.now()),
                byDate.getOrDefault(date,List.of())));
        }
        return new Grid(ym.format(DateTimeFormatter.ofPattern("MMMM yyyy",Locale.US)),
            ym.minusMonths(1).toString(),ym.plusMonths(1).toString(),ym.toString(),cells);
    }
    private void add(Map<LocalDate,List<CalendarEvent>> dest,Activity event,boolean suggested){
        dest.computeIfAbsent(event.getStartTime().toLocalDate(),x->new ArrayList<>()).add(new CalendarEvent(event,suggested));
    }
}
