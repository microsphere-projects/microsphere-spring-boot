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
package io.microsphere.spring.boot.listener;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.context.ConfigurableApplicationContext;

import static java.lang.System.err;

/**
 * {@link SpringApplicationRunListener} Failure Report
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 * @deprecated since 0.2.9, use the {@link org.springframework.context.ApplicationListener} for {@link org.springframework.boot.context.event.SpringApplicationEvent}
 */
@Deprecated(since = "0.2.9", forRemoval = true)
public class FailureReportSpringApplicationRunListener extends SpringApplicationRunListenerAdapter {

    /**
     * Construct a new {@link FailureReportSpringApplicationRunListener}.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   // Typically instantiated by Spring Boot via spring.factories
     *   // io.microsphere.spring.boot.listener.FailureReportSpringApplicationRunListener
     *   SpringApplication app = new SpringApplication(MyApplication.class);
     *   app.run(args);
     * }</pre>
     *
     * @param springApplication the {@link SpringApplication} instance
     * @param args              the command line arguments
     */
    public FailureReportSpringApplicationRunListener(SpringApplication springApplication, String[] args) {
        super(springApplication, args);
    }

    /**
     * Handles application startup failure by printing the exception details to {@link System#err}.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   // This method is called automatically by Spring Boot when the application fails to start.
     *   // The failure report will be printed to System.err:
     *   // "The Spring Boot application fails to start. The causes are as follows:"
     *   // followed by the stack trace.
     * }</pre>
     *
     * @param context   the {@link ConfigurableApplicationContext}, may be {@code null}
     * @param exception the exception that caused the failure
     */
    @Override
    public void failed(ConfigurableApplicationContext context, Throwable exception) {
        err.print("The Spring Boot application fails to start. The causes are as follows:");
        exception.printStackTrace(err);
    }
}
