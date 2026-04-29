package com.minilrs.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

  @Bean
  OpenAPI miniLrsOpenApi() {
    return new OpenAPI()
        .info(new Info()
            .title("MiniLRS API")
            .description("xAPI 1.0.3 Learning Record Store")
            .version("1.0.3"));
  }
}
