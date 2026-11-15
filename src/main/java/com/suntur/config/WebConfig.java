package com.suntur.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.JstlView;

import com.suntur.facade.SunturFacade;
import com.suntur.service.configuracion.ApiKeyService;

/** Configuración MVC: resolutor de vistas JSP y filtro de autenticación y permisos. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final SunturFacade facade;
    private final ApiKeyService apiKeys;

    public WebConfig(SunturFacade facade, ApiKeyService apiKeys) {
        this.facade = facade;
        this.apiKeys = apiKeys;
    }

    @Bean
    public InternalResourceViewResolver jspViewResolver() {
        InternalResourceViewResolver vr = new InternalResourceViewResolver();
        vr.setViewClass(JstlView.class);
        vr.setPrefix("/WEB-INF/views/");
        vr.setSuffix(".jsp");
        return vr;
    }

    /** Fuerza UTF-8 al leer formularios (ñ y tildes) y al escribir respuestas. */
    @Bean
    public CharacterEncodingFilter characterEncodingFilter() {
        CharacterEncodingFilter f = new CharacterEncodingFilter();
        f.setEncoding("UTF-8");
        f.setForceEncoding(true);
        return f;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor(facade))
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/registro", "/css/**", "/js/**", "/img/**", "/institucion/logo", "/error", "/favicon.ico", "/api/**");
        // La API de integración no usa sesión: se protege con claves (X-API-Key)
        registry.addInterceptor(new ApiKeyInterceptor(apiKeys)).addPathPatterns("/api/**");
    }
}
