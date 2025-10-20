package com.malotocs.part2.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Part2KeyWords {
    private Integer peopleCount;
    private String setting; //indoor/outdoor/office
    private List<String> roles; //worker, student
    private List<String> actions; //talking, teaching
    private List<String> props; //laptop, toolbox, desk
    private String mood; //busy, relaxed, happy
    private String timeOfDay; //morning, afternoon
    private String season; //spring, summer, fall, winter
    private String perspective; //eye-level,wide shot, close-up
    private List<String> extras; //optional: weather, background

    public List<String> toList(){
        List<String> out = new ArrayList<>();
        if(peopleCount != null) out.add("people:"+peopleCount);
        if(setting != null) out.add("setting:"+setting);
        if(roles != null) roles.forEach(r-> out.add("role:"+r));
        if(actions != null) actions.forEach(r-> out.add("actions:"+r));
        if(props != null) props.forEach(r-> out.add("props:"+r));

        if(mood != null) out.add("mood:"+mood);
        if(timeOfDay != null) out.add("time:"+timeOfDay);
        if(season != null) out.add("season:"+season);
        if(perspective != null) out.add("perspective:"+perspective);

        if(extras != null) extras.forEach(r-> out.add("extras:"+r));
        return out;
    }
}
