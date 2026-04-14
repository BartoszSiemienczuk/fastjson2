package com.alibaba.fastjson2.issues_7000;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.annotation.JSONType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Regression for <a href="https://github.com/alibaba/fastjson2/issues/7618">#7618</a>:
 * {@link JSONReader.Feature#IgnoreSetNullValue} was ignored by specialized FieldReader
 * subclasses (FieldReaderString, FieldReaderInt32, etc.) even though the feature mask
 * correctly propagated into the FieldReader. Only {@link com.alibaba.fastjson2.reader.FieldReaderObject}
 * honored it.
 */
@Tag("regression")
public class Issue7618 {
    @JSONType(deserializeFeatures = JSONReader.Feature.IgnoreSetNullValue)
    public static class Sample {
        public String str = "default";
        public Boolean bool = Boolean.TRUE;
        public Byte int8 = (byte) 1;
        public Short int16 = (short) 2;
        public Integer int32 = 3;
        public Long int64 = 4L;
        public Float f = 5.0f;
        public Double d = 6.0;
        public BigInteger bi = BigInteger.ONE;
        public BigDecimal bd = BigDecimal.ONE;
        public Number num = 7;
        public Date date = new Date(0);
    }

    @Test
    public void annotation_skips_null_for_all_boxed_types() {
        String json = "{"
                + "\"str\":null,"
                + "\"bool\":null,"
                + "\"int8\":null,"
                + "\"int16\":null,"
                + "\"int32\":null,"
                + "\"int64\":null,"
                + "\"f\":null,"
                + "\"d\":null,"
                + "\"bi\":null,"
                + "\"bd\":null,"
                + "\"num\":null,"
                + "\"date\":null"
                + "}";
        Sample s = JSON.parseObject(json, Sample.class);
        assertEquals("default", s.str);
        assertEquals(Boolean.TRUE, s.bool);
        assertEquals(Byte.valueOf((byte) 1), s.int8);
        assertEquals(Short.valueOf((short) 2), s.int16);
        assertEquals(Integer.valueOf(3), s.int32);
        assertEquals(Long.valueOf(4L), s.int64);
        assertEquals(Float.valueOf(5.0f), s.f);
        assertEquals(Double.valueOf(6.0), s.d);
        assertEquals(BigInteger.ONE, s.bi);
        assertEquals(BigDecimal.ONE, s.bd);
        assertEquals(7, s.num);
        assertEquals(new Date(0), s.date);
    }

    public static class Plain {
        public String str = "default";
        public Integer int32 = 3;
    }

    @Test
    public void without_feature_null_still_overwrites() {
        Plain p = JSON.parseObject("{\"str\":null,\"int32\":null}", Plain.class);
        assertEquals(null, p.str);
        assertEquals(null, p.int32);
    }
}
