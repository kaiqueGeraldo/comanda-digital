package br.com.comanda.shared;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.*;
import tools.jackson.databind.type.LogicalType;

@Configuration
class StrictJson {
    @Bean
    JsonMapperBuilderCustomizer strictTypes() {
        return builder -> builder.enable(tools.jackson.core.StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                        DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .withCoercionConfig(LogicalType.Textual, config -> reject(config,
                        CoercionInputShape.Boolean, CoercionInputShape.Integer, CoercionInputShape.Float))
                .withCoercionConfig(LogicalType.Integer, config -> reject(config,
                        CoercionInputShape.String, CoercionInputShape.EmptyString, CoercionInputShape.Float))
                .withCoercionConfig(LogicalType.Boolean, config -> reject(config,
                        CoercionInputShape.String, CoercionInputShape.EmptyString, CoercionInputShape.Integer));
    }

    private static void reject(MutableCoercionConfig config, CoercionInputShape... shapes) {
        for (var shape : shapes) config.setCoercion(shape, CoercionAction.Fail);
    }
}
