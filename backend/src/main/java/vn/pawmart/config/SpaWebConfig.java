package vn.pawmart.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * Phục vụ bản build React (frontend/dist) ngay trong jar backend.
 *
 * - File có thật trong classpath:/static (js, css, ảnh, favicon) → trả file.
 * - Đường dẫn khác không bắt đầu bằng /api hay /h2-console → trả index.html
 *   để React Router xử lý (deep link /products/abc vẫn mở đúng trang).
 * - Khi chạy dev (chưa copy frontend/dist vào static) thì handler bỏ qua,
 *   frontend vẫn chạy riêng ở Vite 5173 như bình thường.
 */
@Configuration
public class SpaWebConfig implements WebMvcConfigurer {

    private static final ClassPathResource INDEX = new ClassPathResource("static/index.html");

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        if (!INDEX.exists()
                                || resourcePath.startsWith("api/")
                                || resourcePath.startsWith("h2-console")) {
                            return null;
                        }
                        return INDEX;
                    }
                });
    }
}
