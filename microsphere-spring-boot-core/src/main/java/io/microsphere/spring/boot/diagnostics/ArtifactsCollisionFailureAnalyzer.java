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
package io.microsphere.spring.boot.diagnostics;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;
import org.springframework.boot.diagnostics.FailureAnalyzer;

import java.util.Set;

import static java.lang.System.lineSeparator;

/**
 * Artifacts Collision {@link FailureAnalyzer} Class
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
public class ArtifactsCollisionFailureAnalyzer extends AbstractFailureAnalyzer<ArtifactsCollisionException> {

    /**
     * Analyzes the given {@link ArtifactsCollisionException} and produces a {@link FailureAnalysis}
     * containing the collision message and a recommended action to resolve it.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   // This method is called automatically by Spring Boot's failure analysis mechanism.
     *   // Register the analyzer in META-INF/spring.factories:
     *   // org.springframework.boot.diagnostics.FailureAnalyzer=\
     *   //   io.microsphere.spring.boot.diagnostics.ArtifactsCollisionFailureAnalyzer
     * }</pre>
     *
     * @param rootFailure the root cause {@link Throwable}
     * @param cause       the {@link ArtifactsCollisionException} to analyze
     * @return a {@link FailureAnalysis} describing the problem and suggested action
     */
    @Override
    protected FailureAnalysis analyze(Throwable rootFailure, ArtifactsCollisionException cause) {
        return new FailureAnalysis(cause.getMessage(), buildAction(cause), cause);
    }

    private String buildAction(ArtifactsCollisionException cause) {
        Set<String> artifacts = cause.getArtifacts();
        StringBuilder actionBuilder = new StringBuilder("Analyze conflict Artifacts by running the following Maven command in the root directory of the project source code:")
                .append(lineSeparator())
                .append("mvn dependency:tree -Dincludes=");
        for (String artifact : artifacts) {
            actionBuilder.append(artifact).append(",");
        }

        actionBuilder.append(lineSeparator()).append("After analyzing the results, exclude them in the pom.xml file one by one!");

        return actionBuilder.toString();
    }
}
