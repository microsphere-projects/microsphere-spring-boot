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

import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * {@link ConditionEvaluationReport} initializer
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
public class ConditionEvaluationReportInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    /**
     * Initializes the {@link ConditionEvaluationReport} by registering a
     * {@link org.springframework.beans.factory.config.BeanFactoryPostProcessor} that builds
     * the report for the application context's bean factory.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   ConditionEvaluationReportInitializer initializer = new ConditionEvaluationReportInitializer();
     *   initializer.initialize(applicationContext);
     * }</pre>
     *
     * @param applicationContext the {@link ConfigurableApplicationContext} to initialize
     */
    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        applicationContext.addBeanFactoryPostProcessor(ConditionEvaluationReportBuilder::build);
    }
}
