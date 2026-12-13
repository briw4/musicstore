package fr.formation.musicstore.config;

import java.io.IOException;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Serves the Angular site packaged in {@code classpath:/static/}.
 * Existing files are returned as is, and site routes such as {@code /catalogue}
 * return {@code index.html} so that Angular can display the right page.
 */
@Configuration
public class SiteConfiguration implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new AngularRouteResolver());
    }

    static class AngularRouteResolver extends PathResourceResolver {
        @Override
        protected Resource getResource(String resourcePath, Resource location) throws IOException {
            Resource resource = super.getResource(resourcePath, location);
            if (resource != null || isApiPath(resourcePath) || resourcePath.contains(".")) {
                return resource;
            }
            return super.getResource("index.html", location);
        }

        private static boolean isApiPath(String resourcePath) {
            return resourcePath.equals("api") || resourcePath.startsWith("api/");
        }
    }
}
