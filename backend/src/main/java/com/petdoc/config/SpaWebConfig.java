package com.petdoc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Serve o frontend Angular (SPA) empacotado em classpath:/static.
 *
 * - Arquivo existente (js, css, imagens): é servido normalmente.
 * - Rota de navegação sem extensão (ex.: /dashboard, /pets/42): devolve o index.html
 *   e o roteador do Angular resolve a tela no navegador.
 * - API, Swagger e arquivos inexistentes: não caem aqui (404 / tratados pelos controllers).
 */
@Configuration
public class SpaWebConfig implements WebMvcConfigurer {

    private static final String INDEX = "index.html";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .setCacheControl(CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic())
                .resourceChain(true)
                .addResolver(new SpaFallbackResolver());
    }

    static class SpaFallbackResolver extends PathResourceResolver {

        @Override
        protected Resource getResource(String resourcePath, Resource location) throws IOException {
            Resource solicitado = location.createRelative(resourcePath);
            if (solicitado.exists() && solicitado.isReadable()) {
                return solicitado;
            }
            if (!ehRotaDoSpa(resourcePath)) {
                return null;
            }
            Resource index = location.createRelative(INDEX);
            return index.exists() && index.isReadable() ? index : null;
        }

        private boolean ehRotaDoSpa(String caminho) {
            String ultimoSegmento = caminho.substring(caminho.lastIndexOf('/') + 1);
            return !caminho.startsWith("api/")
                    && !caminho.startsWith("actuator/")
                    && !caminho.startsWith("swagger-ui/")
                    && !caminho.startsWith("v3/")
                    && !ultimoSegmento.contains(".");
        }
    }
}
