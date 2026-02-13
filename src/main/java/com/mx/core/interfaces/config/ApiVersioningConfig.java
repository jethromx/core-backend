package com.mx.core.interfaces.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.mx.core.interfaces.versioning.ApiVersionValidator;
import com.mx.core.interfaces.versioning.DeprecationInterceptor;

/**
 * Configuración de versionado de API y política de deprecación.
 */
@Configuration
public class ApiVersioningConfig implements WebMvcConfigurer {

    private final DeprecationInterceptor deprecationInterceptor;
    private final ApiVersionValidator apiVersionValidator;

    public ApiVersioningConfig(
            DeprecationInterceptor deprecationInterceptor,
            ApiVersionValidator apiVersionValidator) {
        this.deprecationInterceptor = deprecationInterceptor;
        this.apiVersionValidator = apiVersionValidator;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Agregar interceptor de deprecación a todas las rutas de API
        registry.addInterceptor(deprecationInterceptor)
                .addPathPatterns("/api/**");
    }

    @Bean
    public FilterRegistrationBean<ApiVersionValidator> apiVersionValidatorFilter() {
        FilterRegistrationBean<ApiVersionValidator> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(apiVersionValidator);
        registrationBean.addUrlPatterns("/api/*");
        registrationBean.setOrder(1); // Ejecutar temprano en la cadena de filtros
        return registrationBean;
    }
}
