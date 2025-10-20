package com.malotocs.part2.domain.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TemplateDetails {

    // This picture was taken {place}.
    private String place;

    // What I notice first is {main_subject}.
    @JsonProperty("main_subject")
    private String mainSubject;

    // On the {left_position}, {left_detail}.
    @JsonProperty("left_position")
    private String leftPosition;          // e.g. "left"
    @JsonProperty("left_detail")
    private String leftDetail;

    // On the {right_position}, {right_detail}.
    @JsonProperty("right_position")
    private String rightPosition;         // e.g. "right"
    @JsonProperty("right_detail")
    private String rightDetail;

    // In the {center_position}, {center_detail}.
    @JsonProperty("center_position")
    private String centerPosition;        // e.g. "center"
    @JsonProperty("center_detail")
    private String centerDetail;

    // In the {foreground_position}, {foreground_detail}.
    @JsonProperty("foreground_position")
    private String foregroundPosition;    // e.g. "foreground"
    @JsonProperty("foreground_detail")
    private String foregroundDetail;

    // In the {background_position}, {background_detail}.
    @JsonProperty("background_position")
    private String backgroundPosition;    // e.g. "background"
    @JsonProperty("background_detail")
    private String backgroundDetail;

    // Overall, it seems like {overall_impression}.
    @JsonProperty("overall_impression")
    private String overallImpression;
}