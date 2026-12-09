package com.ohgiraffer.tukk_tak.tukk_tak.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

// 응답의 LocalDateTime에 서버 시간대 표시를 붙여서 내보냄
@Configuration
public class JacksonTimeZoneConfig {

    @Bean
    public JacksonModule localDateTimeOffsetModule() {
        SimpleModule module = new SimpleModule();
        module.addSerializer(LocalDateTime.class, new ValueSerializer<LocalDateTime>() {
            @Override
            public void serialize(LocalDateTime value, JsonGenerator gen, SerializationContext context) {
                String formatted = value.atZone(ZoneId.systemDefault())
                        .toOffsetDateTime()
                        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
                gen.writeString(formatted);
            }
        });
        return module;
    }
}