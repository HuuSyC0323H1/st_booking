/**
 *
 */
package com.nv.bookingservice.utils;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author NV-Dev
 *
 */
public class ConvertUtils extends BeanUtils {

    public static final ObjectMapper MAPPER = new ObjectMapper()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public static <T> T requestToObject(String data, Class<T> clazz) {
        try {
            JSONObject jsonObj = new JSONObject(data);
            JsonNode root = MAPPER.readTree(data);
            String dataJsonObject = (!"null".equals(root.get("data").toString()) || root.get("data") == null)
                    ? root.get("data").toString()
                    : "{}";
            jsonObj.put("data", dataJsonObject);
            jsonObj.put("dataString", root.get("data").toString());
            return MAPPER.readValue(jsonObj.toString(), clazz);

        } catch (JsonParseException e) {
            e.printStackTrace();
        } catch (JsonMappingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static <T> List<T> convertStringToList(String data, Class<T> clazz) {
        List<T> lists = new ArrayList<T>();
        JSONArray jsonArray = new JSONArray(data);
        if (jsonArray != null) {
            lists = IntStream.range(0, jsonArray.length())
                    .mapToObj(i -> toObject(jsonArray.get(i).toString(), clazz))
                    .collect(Collectors.toList());
        }
        return lists;
    }

    public static JSONObject convertStringToJsonObject(String data) {
        if (StringUtilCustom.isEmpty(data))
            return new JSONObject();
        return new JSONObject(data);
    }

    public static JSONObject convertObjToJsonObject(Object obj) {
        return convertStringToJsonObject(convertObjectToString(obj));
    }

    public static <T> T toObject(String data, Class<T> clazz) {
        try {
            return MAPPER.readValue(data, clazz);
        } catch (JsonParseException e) {
            e.printStackTrace();
        } catch (JsonMappingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

//        public static <T> T jsonObjectToObject(String data, Class<T> clazz) {
//		try {
//                        ObjectMapper mapper = new ObjectMapper();
//
//			JsonNode root = mapper.readTree(data);
//                        
//                        JsonNode data = root.get("data");
//                        
//
//			return MAPPER.readValue(data, clazz);
//		} catch (JsonParseException e) {
//			e.printStackTrace();
//		} catch (JsonMappingException e) {
//			e.printStackTrace();
//		} catch (IOException e) {
//			e.printStackTrace();
//		}
//		return null;
//	}

    public static <T> String convertObjectToString(T obj) {
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return "";
    }

    public static Long convertToLong(String data) {
        return StringUtils.isEmpty(data) ? null : Long.parseLong(data);
    }

    public static Double convertToDouble(String data) {
        return StringUtils.isEmpty(data) ? null : Double.parseDouble(data);
    }

    public static String convertToString(String data, String regex) {
        if (regex != null && !data.matches(regex))
            throw new IllegalArgumentException("phone doesn't valid");
        return data;
    }

    public static Map<String, Object> convertToMap(Object... arrs) {
        Map<String, Object> results = new HashMap<String, Object>();
        if (arrs != null && arrs.length % 2 == 0) {
            for (int i = 0; i < arrs.length; i += 2) {
                results.put(arrs[i].toString(), arrs[i + 1]);
            }
        }
        return results;
    }

    public static Map<String, String> convertToMap(String... args) {
        if (args == null || args.length % 2 != 0)
            return null;
        Map<String, String> maps = new HashMap<>();
        for (int i = 0; i < args.length; i += 2) {
            maps.put(args[i], args[i + 1]);
        }
        return maps;
    }

    public static Map<String, String> convertToMap(List<String> args) {
        if (args == null || args.size() % 2 != 0)
            return null;
        Map<String, String> maps = new HashMap<String, String>();
        for (int i = 0; i < args.size(); i += 2) {
            maps.put(args.get(i), args.get(i + 1));
        }
        return maps;
    }

    public static <T> List<List<T>> splitList(List<T> inputs, int size) {
        List<List<T>> outputs = new ArrayList<List<T>>();
        List<Integer> indexs = new ArrayList<>();
        indexs.add(0);
        for (int i = 0; i < inputs.size(); ) {
            i = i + size > inputs.size() ? inputs.size() : i + size;
            indexs.add(i);
        }
        for (int i = 0; i < indexs.size() - 1; i++) {
            List<T> childs = inputs.subList(indexs.get(i), indexs.get(i + 1));
            outputs.add(childs);
        }
        return outputs;
    }

    public static <T> void convertToObject(String[] values, String[] fields, T objs)
            throws NumberFormatException, ParseException {
        try {
            if (objs == null)
                return;
            BeanWrapper targetWrap = PropertyAccessorFactory.forBeanPropertyAccess(objs);
            SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd-HH:mm:ss");// 1994-04-27-12:00:00
            for (int i = 0; i < fields.length; i++) {
                String field = fields[i];
                String value = (i >= values.length ? null : values[i]);
                if (targetWrap.isWritableProperty(field)) {
                    Class<?> clazz = targetWrap.getPropertyType(field);
                    if (StringUtils.isEmpty(value)) {
                        targetWrap.setPropertyValue(field, null);
                        continue;
                    }
                    if (Double.class.isAssignableFrom(clazz)) {
                        Double doubleVal = Double.parseDouble(value);
                        targetWrap.setPropertyValue(field, doubleVal);
                    } else if (Long.class.isAssignableFrom(clazz)) {
                        Long longVal = Long.parseLong(value);
                        targetWrap.setPropertyValue(field, longVal);
                    } else if (BigDecimal.class.isAssignableFrom(clazz)) {
                        BigDecimal bigDecimalVal = new BigDecimal(value);
                        targetWrap.setPropertyValue(field, bigDecimalVal);
                    } else if (Date.class.isAssignableFrom(clazz)) {
                        Date dateVal = df.parse(value);
                        targetWrap.setPropertyValue(field, dateVal);
                    } else {
                        targetWrap.setPropertyValue(field, value.toString());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static <T> String getInsertQuery(T obj) throws IllegalArgumentException, IllegalAccessException {
        if (obj == null)
            return null;
        StringBuffer query = new StringBuffer(" INTO ");
        StringBuffer params = new StringBuffer("");
        StringBuffer values = new StringBuffer("");
        Field[] fields = obj.getClass().getDeclaredFields();
        String formatDate = "yyyy/MM/dd HH:mm:ss";
        SimpleDateFormat df = new SimpleDateFormat(formatDate);
        BeanWrapper beanWrapper = PropertyAccessorFactory.forBeanPropertyAccess(obj);
        for (Field field : fields) {
            Object value = beanWrapper.getPropertyValue(field.getName());
            if (value == null || "id".equals(field.getName().toLowerCase()))
                continue;
            StringBuffer valueStr = new StringBuffer(value.toString());
            Column col = field.getAnnotation(Column.class);
            String colName = col.name();
            if (value instanceof Date) {
                Date dateVal = (Date) value;
                // TO_DATE('2003/05/03 21:02:44', 'yyyy/mm/dd hh24:mi:ss')
                valueStr = new StringBuffer("TO_DATE('" + df.format(dateVal) + "', 'yyyy/mm/dd hh24:mi:ss')");
            } else if (value instanceof String) {
                valueStr = new StringBuffer("'" + value.toString() + "'");
            }
            appendParams(params, colName);
            appendValues(values, valueStr.toString());
        }
        if (StringUtils.isEmpty(params.toString()) || StringUtils.isEmpty(values.toString()))
            return null;
        Table table = obj.getClass().getAnnotation(Table.class);
        query.append(table.name()).append(" ( ").append(params).append(" ) VALUES ( ").append(values).append(" )");
        return query.toString();
    }

    private static void appendParams(StringBuffer params, String value) {
        if (params.length() != 0)
            params.append(",");
        params.append(value);
    }

    private static void appendValues(StringBuffer values, String value) {
        if (values.length() != 0)
            values.append(",");
        values.append(value);
    }

    // xml
    public static <T> String convertObjectToXml(Object data, Class<?> responseType) throws JAXBException {
        JAXBContext jaxbContext = JAXBContext.newInstance(responseType);
        Marshaller marshaller = jaxbContext.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.setProperty(Marshaller.JAXB_FRAGMENT, true);
        StringWriter sw = new StringWriter();
        marshaller.marshal(data, sw);
        return sw.toString();
    }

    public static Document convertStringToDocument(String xml) {
        Document document = null;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            document = builder.parse(new InputSource(new StringReader(xml)));
        } catch (Exception e) {
        }
        return document;
    }

    public static org.jsoup.nodes.Document convertStringToJsoupDocument(String htmlText) {
        return Jsoup.parse(htmlText);
    }

    public static Integer convertToInt(Boolean val) {
        return val ? 1 : 0;
    }

    public static Map<String, String> parseQueryString(String query) {
        Map<String, String> result = new HashMap<>();

        if (query == null || query.trim().isEmpty()) {
            return result;
        }

        String[] pairs = query.split("&");

        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            String key = decode(keyValue[0]);
            String value = keyValue.length > 1 ? decode(keyValue[1]) : "";
            result.put(key, value);
        }

        return result;
    }

    private static String decode(String s) {
        try {
            return java.net.URLDecoder.decode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }

    public static  <T> List<T> convertList(Object input, Class<T> clazz) {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.convertValue(input, mapper.getTypeFactory().constructCollectionType(List.class, clazz));
    }
}
