/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.nv.bookingservice.model.document;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

/**
 * @author Nguyen
 */
@Document(collection = "regions")
@Data
@EqualsAndHashCode(of = {"id"})
@JsonIgnoreProperties(ignoreUnknown = true)
@SuppressWarnings("java:S1104")
public class Region {
    @Id
    public String id;

    public String name;

    @Field("vietnamDelta_code")
    private String vietnamDeltaCode;

    public String logo;

    @Field("name_ascii")
    public String nameAscii;

    @Field("code_name")
    public String codeName;

    public Integer status = 2;

    private GeoJsonPoint loc;

    @Field("lang_code")
    public String langCode = "vi";

    @Field("thumbnails")
    public List<String> thumbnails;

    @Field("mapping_location")
    private Long mappingLocation;


    @Field("vietnamArea_code")
    private String vietnamAreaCode;

    @Field("header_home")
    private List<HeaderHome> headerHome;

    @Data
    public static class HeaderHome {
        private String postId;
    }



}
