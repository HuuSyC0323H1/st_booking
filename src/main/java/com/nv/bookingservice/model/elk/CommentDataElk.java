package com.nv.bookingservice.model.elk;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
public class CommentDataElk {

    @JsonProperty("comment_count")
    @Field(value = "comment_count")
    private Integer commentCount;

    @JsonProperty("count_1")
    @Field(value = "count_1")
    private Integer count1;

    @JsonProperty("count_2")
    @Field(value = "count_2")
    private Integer count2;

    @JsonProperty("count_3")
    @Field(value = "count_3")
    private Integer count3;

    @JsonProperty("count_4")
    @Field(value = "count_4")
    private Integer count4;

    @JsonProperty("count_5")
    @Field(value = "count_5")
    private Integer count5;

    @JsonProperty("evaluate_point")
    @Field(value = "evaluate_point")
    private Double evaluatePoint;
}
