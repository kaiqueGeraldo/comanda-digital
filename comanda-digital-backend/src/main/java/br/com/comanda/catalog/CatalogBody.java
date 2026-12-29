package br.com.comanda.catalog;

import br.com.comanda.shared.*;
import java.io.*;
import java.lang.reflect.Type;
import org.springframework.core.MethodParameter;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;
import tools.jackson.databind.ObjectMapper;

@ControllerAdvice(basePackageClasses=Products.class)
class CatalogBody extends RequestBodyAdviceAdapter {
    private final ObjectMapper mapper;
    CatalogBody(ObjectMapper mapper) { this.mapper=mapper; }

    public boolean supports(MethodParameter p, Type type, Class<? extends HttpMessageConverter<?>> converter) {
        return true;
    }

    public HttpInputMessage beforeBodyRead(HttpInputMessage input, MethodParameter p, Type type,
                                           Class<? extends HttpMessageConverter<?>> converter) throws IOException {
        byte[] bytes=input.getBody().readNBytes(16385);
        if (bytes.length>16384) throw new ApiFailure(413,"PAYLOAD_TOO_LARGE","Envie menos dados.");
        try {
            var raw=java.nio.charset.StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes));
            Idempotency.validate(mapper.readTree(raw.toString()));
        } catch (tools.jackson.core.JacksonException | java.nio.charset.CharacterCodingException e) {
            throw ApiFailure.invalid("request");
        }
        return new HttpInputMessage() {
            public HttpHeaders getHeaders() { return input.getHeaders(); }
            public InputStream getBody() { return new ByteArrayInputStream(bytes); }
        };
    }
}
