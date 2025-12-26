package com.nv.bookingservice.model.elk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "smarttravel_v2")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContentElk{

    @Id
    @JsonProperty("id")
    @Field(name = "_id",type = FieldType.Text)
    private String id;

    @JsonProperty("old_id")
    @Field(name = "old_id",type = FieldType.Text)
    private String oldId;

    @JsonProperty("status")
    @Field(name = "status", type = FieldType.Long)
    private Integer status;

    @JsonProperty("content_type")
    @Field(name = "content_type", type = FieldType.Text)
    private String contentType;

    @JsonProperty("content_name")
    @Field(name = "content_name", type = FieldType.Text)
    private String contentName;

    @JsonProperty("lang_code")
    @Field(name = "lang_code", type = FieldType.Text)
    private String langCode;

    @JsonProperty("name")
    @Field(name = "name", type = FieldType.Text)
    private String name;

    @JsonProperty("url_alias")
    @Field(name = "url_alias", type = FieldType.Text)
    private String urlAlias;

    @JsonProperty("short_description")
    @Field(name = "short_description", type = FieldType.Text)
    private String shortDescription;

    @JsonProperty("description")
    @Field(name = "description", type = FieldType.Text)
    private String description;

    @JsonProperty("category_tree_id")
    @Field(name = "category_tree_id")
    private String categoryTreeId;

    @JsonProperty("category_tree_name")
    @Field(name = "category_tree_name")
    private String categoryTreeName;

    @JsonProperty("category_tree_code")
    @Field(name = "category_tree_code")
    private String categoryTreeCode;

    @JsonProperty("_score")
    @Field(name = "_score")
    private String score;

    @JsonProperty("source")
    @Field(name = "source")
    private String source;

    @JsonProperty("tags")
    @Field(name = "tags")
    private List<String> tags;

    @JsonProperty("logo")
    @Field(name = "logo")
    private String logo;

    @JsonProperty("banner")
    @Field(name = "banner")
    private String banner;

    @JsonProperty("thumbnails")
    @Field(name = "thumbnails")
    private List<String> thumbnails;

    @JsonProperty("video")
    @Field(name = "video")
    private List<String> video;

    @JsonProperty("note_history")
    @Field(name = "note_history")
    private String noteHistory;

    @JsonProperty("country_code")
    @Field(name = "country_code")
    private String countryCode;

    @JsonProperty("user")
    @Field(name = "user")
    private String user;

    @JsonProperty("hashtags")
    @Field(name = "hashtags")
    private List<Long> hashtags;

    @JsonProperty("hashtag_templates")
    @Field(name = "hashtag_templates")
    private List<Long> hashtagTemplates;

    @JsonProperty("publish_date")
    @Field(name = "publish_date")
    private Date publishDate;

    @JsonProperty("delete_at")
    @Field(name = "delete_at")
    private Date deletedAt;

    @JsonProperty("parent_id")
    @Field(name = "parent_id")
    private String parentId;

    @JsonProperty("is_trend")
    @Field(name = "is_trend")
    private Boolean isTrend;

    @JsonProperty("is_hot")
    @Field(name = "is_hot")
    private Boolean isHot;

    @JsonProperty("is_like")
    @Field(name = "is_like")
    private Boolean isLike;

    @JsonProperty("is_featured")
    @Field(name = "is_featured")
    private Boolean isFeatured;

    @JsonProperty("like_count")
    @Field(name = "like_count")
    private Integer likeCount;

    @JsonProperty("view_count")
    @Field(name = "view_count")
    private Integer viewCount;

    @JsonProperty("comment_data")
    @Field(name = "comment_data")
    private CommentDataElk commentData;

    @JsonProperty("region")
    @Field(name = "region")
    private List<String> region;

    @JsonProperty("region_name")
    @Field(name = "region_name")
    private String regionName;

    @JsonProperty("data_loc")
    @Field(name = "data_loc")
    private String dataLoc;

    @JsonProperty("created")
    @Field(name = "created")
    private Date created;

    @JsonProperty("modified")
    @Field(name = "modified")
    private Date modified;

    @JsonProperty("place_note")
    @Field(name = "place_note")
    private PlaceNoteElk placeNote;

    @JsonProperty("meta_data")
    @Field(name = "meta_data")
    private MetaDataElk metaData;

}
