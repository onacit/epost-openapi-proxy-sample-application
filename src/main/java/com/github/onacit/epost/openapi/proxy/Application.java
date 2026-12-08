package com.github.onacit.epost.openapi.proxy;

import com.github.jinahya.epost.openapi.proxy.web.bind.ApiCacheNames;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.hateoas.config.EnableHypermediaSupport;
import org.springframework.hateoas.support.WebStack;

@EnableHypermediaSupport(
        type = {
                EnableHypermediaSupport.HypermediaType.HAL
        },
        stacks = {
                WebStack.WEBFLUX
        }
)
@ComponentScan(
        basePackageClasses = {
                Application.class,
                com.github.jinahya.epost.openapi.proxy.NoOp.class
        }
)
@EnableCaching // caches the /api services' upstream responses; configured with spring.cache.*
@SpringBootApplication
public class Application {

    public static void main(final String... args) {
        SpringApplication.run(Application.class, args);
    }

    /**
     * Declares the default {@code CacheManager} for {@code @EnableCaching}. Required because the gateway's local
     * response cache adds another one ({@code gatewayCacheManager}).
     *
     * @param cacheManager the {@code CacheManager} Spring Boot auto-configures from {@code spring.cache.*}.
     * @return a caching configurer.
     */
    @Bean
    CachingConfigurer cachingConfigurer(
            @Qualifier(ApiCacheNames.CACHE_MANAGER) final ObjectProvider<CacheManager> cacheManager) {
        return new CachingConfigurer() {
            @Override
            public CacheManager cacheManager() {
                return cacheManager.getObject();
            }
        };
    }
}
