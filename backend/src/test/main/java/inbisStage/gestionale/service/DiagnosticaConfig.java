package inbisStage.gestionale.service;

    import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.http.converter.HttpMessageConverter;
import java.util.List;

@Configuration
public class DiagnosticaConfig implements WebMvcConfigurer {

    @Override
    public void extendMessageConverters(
            List<HttpMessageConverter<?>> converters) {

        System.out.println("=== MESSAGE CONVERTERS ===");

        converters.forEach(converter ->
            System.out.println(converter.getClass().getName())
        );
    }
}


