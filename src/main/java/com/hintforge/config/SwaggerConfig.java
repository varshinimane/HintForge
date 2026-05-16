package com.hintforge.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * SwaggerConfig - Configures the OpenAPI / Swagger UI documentation.
 *
 * After adding SpringDoc dependency, Swagger auto-generates docs.
 * This class customizes the title, description, and metadata shown
 * at the top of the Swagger UI page.
 *
 * Access Swagger UI at: http://localhost:8080/swagger-ui.html
 * Access raw JSON spec: http://localhost:8080/api-docs
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI hintForgeOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HintForge API")
                        .description("""
                                ## 🔨 HintForge — AI-Powered LeetCode Hint Generator
                                
                                HintForge helps you **think** through LeetCode problems — not copy solutions.
                                
                                ### What it does:
                                - Detects the **DSA topic** of your problem
                                - Returns **3 progressive hints** (beginner → optimization)
                                - Suggests **brute force direction** without code
                                - Gives **optimized approach clues**
                                - Lists **edge cases** to consider
                                - Tells you the **expected time complexity**
                                
                                ### What it NEVER does:
                                - ❌ Returns full code solutions
                                - ❌ Directly solves the problem
                                
                                ### How to use:
                                1. Set your `OPENROUTER_API_KEY` environment variable
                                2. Call `POST /api/hints/generate` with your problem details
                                3. Get AI-powered hints instantly!
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("HintForge")
                                .url("https://github.com/hintforge"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server")
                ));
    }
}
