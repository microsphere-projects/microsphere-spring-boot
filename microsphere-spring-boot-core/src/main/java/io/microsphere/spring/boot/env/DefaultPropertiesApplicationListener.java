/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.microsphere.spring.boot.env;

import io.microsphere.logging.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.EnumerablePropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.io.IOException;
import java.net.URL;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static io.microsphere.collection.SetUtils.newLinkedHashSet;
import static io.microsphere.logging.LoggerFactory.getLogger;
import static io.microsphere.spring.boot.util.SpringApplicationUtils.getDefaultPropertiesResources;
import static io.microsphere.spring.boot.util.SpringApplicationUtils.getResourceLoader;
import static io.microsphere.spring.core.env.PropertySourcesUtils.getDefaultProperties;
import static io.microsphere.spring.core.io.ResourceLoaderUtils.getResourcePatternResolver;
import static org.springframework.core.io.support.SpringFactoriesLoader.loadFactories;

/**
 * {@link ApplicationListener} implementation that handles {@link ApplicationEnvironmentPreparedEvent}
 * to process and merge default properties from various sources into Spring Boot application environment.
 *
 * <p>This listener works at {@link ApplicationEnvironmentPreparedEvent} phase, which occurs after the
 * {@link org.springframework.core.env.Environment} is prepared but before the application context
 * is created. It collects default properties from multiple sources including:</p>
 *
 * <ul>
 *   <li>{@link DefaultPropertiesPostProcessor} implementations loaded via Spring Factories mechanism</li>
 *   <li>Resources specified through {@link io.microsphere.spring.boot.util.SpringApplicationUtils#getDefaultPropertiesResources()}</li>
 * </ul>
 *
 * <h2>Example Usage</h2>
 * <p>Example usage in a custom {@link DefaultPropertiesPostProcessor}:</p>
 *
 * <pre>{@code
 * public class CustomDefaultPropertiesPostProcessor implements DefaultPropertiesPostProcessor {
 *
 *     @Override
 *     public void initializeResources(Set<String> defaultPropertiesResources) {
 *         defaultPropertiesResources.add("classpath*:META-INF/custom-default.properties");
 *     }
 *
 *     @Override
 *     public void postProcess(Map<String> defaultProperties) {
 *         // Add or modify default properties
 *         defaultProperties.put("custom.property", "defaultValue");
 *     }
 * }
 * }</pre>
 *
 * <p>Register the processor in META-INF/spring.factories:</p>
 *
 * <pre>{@code
 * io.microsphere.spring.boot.env.DefaultPropertiesPostProcessor=\
 * com.example.CustomDefaultPropertiesPostProcessor
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see SpringApplication#setDefaultProperties
 * @see DefaultPropertiesPostProcessor
 * @since 1.0.0
 */
public class DefaultPropertiesApplicationListener implements ApplicationListener<ApplicationEnvironmentPreparedEvent>, Ordered {

    public static final int DEFAULT_ORDER = LOWEST_PRECEDENCE - 1;

    private static final Logger logger = getLogger(DefaultPropertiesApplicationListener.class);

    private int order;

    /**
     * Constructs a new {@link DefaultPropertiesApplicationListener} with the
     * {@link #DEFAULT_ORDER default order}.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   DefaultPropertiesApplicationListener listener = new DefaultPropertiesApplicationListener();
     *   listener.onApplicationEvent(event);
     * }</pre>
     */
    public DefaultPropertiesApplicationListener() {
        this.setOrder(DEFAULT_ORDER);
    }

    /**
     * Handles the {@link ApplicationEnvironmentPreparedEvent} by processing and merging
     * default properties from various sources into the Spring Boot application environment.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   DefaultPropertiesApplicationListener listener = new DefaultPropertiesApplicationListener();
     *   // Typically invoked automatically by the Spring event system:
     *   listener.onApplicationEvent(applicationEnvironmentPreparedEvent);
     * }</pre>
     *
     * @param event the {@link ApplicationEnvironmentPreparedEvent} indicating the environment is prepared
     */
    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        ConfigurableEnvironment environment = event.getEnvironment();
        SpringApplication springApplication = event.getSpringApplication();
        processDefaultProperties(environment, springApplication);
    }

    private void processDefaultProperties(ConfigurableEnvironment environment, SpringApplication springApplication) {
        Map<String, Object> defaultProperties = getDefaultProperties(environment);
        postProcessDefaultProperties(springApplication, defaultProperties);
        logDefaultProperties(springApplication, defaultProperties);
    }

    private void postProcessDefaultProperties(SpringApplication springApplication, Map<String, Object> defaultProperties) {
        ResourceLoader resourceLoader = getResourceLoader(springApplication);
        ClassLoader classLoader = resourceLoader.getClassLoader();
        PropertySourceLoaders propertySourceLoaders = new PropertySourceLoaders(resourceLoader);
        List<DefaultPropertiesPostProcessor> defaultPropertiesPostProcessors = loadFactories(DefaultPropertiesPostProcessor.class, classLoader);
        // Execute all DefaultPropertiesPostProcessor instances
        for (DefaultPropertiesPostProcessor defaultPropertiesPostProcessor : defaultPropertiesPostProcessors) {
            postProcessDefaultProperties(defaultPropertiesPostProcessor, propertySourceLoaders, resourceLoader, defaultProperties);
        }

        // Load the default properties resources in a manner compatible with SpringApplicationUtils#getDefaultPropertiesResources
        loadDefaultPropertiesResources(propertySourceLoaders, resourceLoader, defaultProperties);
    }

    private void loadDefaultPropertiesResources(PropertySourceLoaders propertySourceLoaders,
                                                ResourceLoader resourceLoader,
                                                Map<String, Object> defaultProperties) {
        Set<String> defaultPropertiesResources = getDefaultPropertiesResources();
        if (logger.isTraceEnabled()) {
            logger.trace("Start loading the 'defaultProperties' resources from SpringApplicationUtils#getDefaultPropertiesResources: {}", defaultPropertiesResources);
        }
        loadDefaultProperties(defaultPropertiesResources, propertySourceLoaders, resourceLoader, defaultProperties);
    }

    private void postProcessDefaultProperties(DefaultPropertiesPostProcessor defaultPropertiesPostProcessor,
                                              PropertySourceLoaders propertySourceLoaders,
                                              ResourceLoader resourceLoader,
                                              Map<String, Object> defaultProperties) {
        Set<String> defaultPropertiesResources = newLinkedHashSet();

        String processorClassName = defaultPropertiesPostProcessor.getClass().getName();

        if (logger.isTraceEnabled()) {
            logger.trace("DefaultPropertiesPostProcessor '{}' start processing 'defaultProperties': {}", processorClassName, defaultPropertiesResources);
        }
        defaultPropertiesPostProcessor.initializeResources(defaultPropertiesResources);

        // load "defaultProperties"
        loadDefaultProperties(defaultPropertiesResources, propertySourceLoaders, resourceLoader, defaultProperties);

        defaultPropertiesPostProcessor.postProcess(defaultProperties);
        if (logger.isTraceEnabled()) {
            logger.trace("DefaultPropertiesPostProcessor '{}' end processing 'defaultProperties': {}", processorClassName, defaultPropertiesResources);
        }
    }

    private void loadDefaultProperties(Collection<String> defaultPropertiesResources,
                                       PropertySourceLoaders propertySourceLoaders,
                                       ResourceLoader resourceLoader,
                                       Map<String, Object> defaultProperties) {
        if (logger.isTraceEnabled()) {
            logger.trace("Start loading the 'defaultProperties' resource path list: {}", defaultPropertiesResources);
        }
        ResourcePatternResolver resourcePatternResolver = getResourcePatternResolver(resourceLoader);
        for (String defaultPropertiesResource : defaultPropertiesResources) {
            try {
                for (Resource resource : resourcePatternResolver.getResources(defaultPropertiesResource)) {
                    loadDefaultProperties(resource, propertySourceLoaders, defaultProperties);
                }
            } catch (IOException e) {
                logger.warn("'defaultProperties' resource [location: {}] does not exist, please make sure the resource is correct!", defaultPropertiesResource, e);
            }
        }
    }

    private void loadDefaultProperties(Resource resource, PropertySourceLoaders propertySourceLoaders,
                                       Map<String, Object> defaultProperties) throws IOException {
        boolean loaded = false;
        URL url = resource.getURL();
        String resourceLocation = url.getPath();
        List<PropertySource<?>> propertySources = propertySourceLoaders.load(resourceLocation, resource);
        for (PropertySource propertySource : propertySources) {
            if (propertySource instanceof EnumerablePropertySource) {
                merge((EnumerablePropertySource) propertySource, defaultProperties);
                loaded = true;
            }
        }
        if (logger.isTraceEnabled()) {
            logger.trace("'defaultProperties' resource [location: {}] loads into {} PropertySources , loaded : {}",
                    resourceLocation, propertySources.size(), loaded);
        }
    }

    private void merge(EnumerablePropertySource<?> propertySource, Map<String, Object> defaultProperties) {
        if (logger.isTraceEnabled()) {
            logger.trace("'defaultProperties' PropertySource[{}] tries to merge!", propertySource);
        }
        String[] propertyNames = propertySource.getPropertyNames();
        for (String propertyName : propertyNames) {
            Object propertyValue = propertySource.getProperty(propertyName);
            Object oldPropertyValue = defaultProperties.putIfAbsent(propertyName, propertyValue);
            if (oldPropertyValue == null) {
                if (logger.isTraceEnabled()) {
                    logger.trace("'defaultProperties' attribute [name: {}, value: {}] added successfully!", propertyName, propertyValue);
                }
            } else {
                logger.warn("'defaultProperties' attribute [name: {}, old-value: {}] already exists, new-value[{}] will not be merged!",
                        propertyName, oldPropertyValue, propertyValue);
            }
        }
    }

    private void logDefaultProperties(SpringApplication springApplication, Map<String, Object> defaultProperties) {
        if (logger.isTraceEnabled()) {
            logger.trace("SpringApplication[sources:{}] defaultProperties:", springApplication.getSources());
            defaultProperties.forEach((key, value) -> {
                logger.trace("'{}' = {}", key, value);
            });
        }
    }

    /**
     * Returns the order value of this listener. Lower values have higher priority.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   DefaultPropertiesApplicationListener listener = new DefaultPropertiesApplicationListener();
     *   int order = listener.getOrder();
     *   System.out.println("Listener order: " + order);
     * }</pre>
     *
     * @return the order value of this listener
     */
    @Override
    public int getOrder() {
        return order;
    }

    /**
     * Sets the order value of this listener. Lower values have higher priority.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   DefaultPropertiesApplicationListener listener = new DefaultPropertiesApplicationListener();
     *   listener.setOrder(Ordered.HIGHEST_PRECEDENCE);
     * }</pre>
     *
     * @param order the order value to set
     */
    public void setOrder(int order) {
        this.order = order;
    }
}
