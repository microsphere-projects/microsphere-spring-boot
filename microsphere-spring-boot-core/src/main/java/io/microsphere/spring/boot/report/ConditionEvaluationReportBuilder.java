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
package io.microsphere.spring.boot.report;

import io.microsphere.annotation.Nonnull;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;

import java.util.Map;

import static io.microsphere.collection.MapUtils.newConcurrentHashMap;
import static io.microsphere.collection.MapUtils.newLinkedHashMap;
import static java.util.Collections.unmodifiableMap;
import static org.springframework.util.ObjectUtils.identityToString;

/**
 * Spring Boot Condition evaluation report builder
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
abstract class ConditionEvaluationReportBuilder {

    private static final Map<ConfigurableListableBeanFactory, ConditionEvaluationReport> reports = newConcurrentHashMap();

    /**
     * Builds or retrieves a cached {@link ConditionEvaluationReport} for the given bean factory.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   ConfigurableListableBeanFactory beanFactory = applicationContext.getBeanFactory();
     *   ConditionEvaluationReport report = ConditionEvaluationReportBuilder.build(beanFactory);
     * }</pre>
     *
     * @param beanFactory the {@link ConfigurableListableBeanFactory} to build the report for
     * @return the {@link ConditionEvaluationReport} associated with the given bean factory
     */
    static ConditionEvaluationReport build(ConfigurableListableBeanFactory beanFactory) {
        return reports.computeIfAbsent(beanFactory, ConditionEvaluationReport::get);
    }

    /**
     * Returns an unmodifiable map of all cached {@link ConditionEvaluationReport} instances,
     * keyed by their bean factory identifiers.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   Map<String, ConditionEvaluationReport> reportsMap = ConditionEvaluationReportBuilder.getReportsMap();
     *   reportsMap.forEach((id, report) -> {
     *       System.out.println("Context: " + id + ", Exclusions: " + report.getExclusions());
     *   });
     * }</pre>
     *
     * @return an unmodifiable map of bean factory IDs to their {@link ConditionEvaluationReport}
     */
    static Map<String, ConditionEvaluationReport> getReportsMap() {
        Map<String, ConditionEvaluationReport> reportsMap = newLinkedHashMap(reports.size());
        reports.forEach((beanFactory, report) -> {
            String id = getBeanFactoryId(beanFactory);
            reportsMap.put(id, report);
        });
        return unmodifiableMap(reportsMap);
    }

    /**
     * Resolves the identifier for the given {@link ConfigurableListableBeanFactory}.
     * If the factory is a {@link DefaultListableBeanFactory}, its serialization ID is returned;
     * otherwise, an identity string is generated.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   ConfigurableListableBeanFactory beanFactory = applicationContext.getBeanFactory();
     *   String id = ConditionEvaluationReportBuilder.getBeanFactoryId(beanFactory);
     *   System.out.println("BeanFactory ID: " + id);
     * }</pre>
     *
     * @param beanFactory the {@link ConfigurableListableBeanFactory} to resolve the ID for
     * @return the identifier string for the given bean factory, never {@code null}
     */
    @Nonnull
    static String getBeanFactoryId(ConfigurableListableBeanFactory beanFactory) {
        if (beanFactory instanceof DefaultListableBeanFactory) {
            return ((DefaultListableBeanFactory) beanFactory).getSerializationId();
        }
        return identityToString(beanFactory);
    }

    private ConditionEvaluationReportBuilder() {
    }
}
