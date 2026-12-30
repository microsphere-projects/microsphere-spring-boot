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

import io.microsphere.annotation.ConfigurationProperty;
import io.microsphere.classloading.Artifact;
import io.microsphere.classloading.ArtifactDetector;
import io.microsphere.classloading.MavenArtifact;
import io.microsphere.logging.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationContextInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.io.ResourceLoader;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

import static io.microsphere.annotation.ConfigurationProperty.APPLICATION_SOURCE;
import static io.microsphere.collection.CollectionUtils.size;
import static io.microsphere.collection.MapUtils.newLinkedHashMap;
import static io.microsphere.collection.SetUtils.newLinkedHashSet;
import static io.microsphere.constants.SeparatorConstants.LINE_SEPARATOR;
import static io.microsphere.logging.LoggerFactory.getLogger;
import static io.microsphere.spring.boot.constants.PropertyConstants.MICROSPHERE_SPRING_BOOT_PROPERTY_NAME_PREFIX;
import static io.microsphere.spring.boot.util.SpringApplicationUtils.getResourceLoader;

/**
 * {@link ApplicationListener} to detect and diagnose artifacts collision in the application classpath.
 * <p>
 * This listener will be triggered when {@link ApplicationContextInitializedEvent} is published,
 * and it will scan all artifacts in the classpath to detect if there are any duplicate artifacts
 * (same group ID and artifact ID) existing.
 *
 * <h2>Example Usage</h2>
 * <p>
 * To enable this diagnosis, set the property:
 * <pre>
 * microsphere.spring.boot.artifacts-collision.enabled=true
 * </pre>
 * <p>
 * Example configuration in application.properties:
 * <pre>
 * microsphere.spring.boot.artifacts-collision.enabled=true
 * </pre>
 * <p>
 * Example configuration in application.yml:
 * <pre>
 * microsphere:
 *   spring:
 *     boot:
 *       artifacts-collision:
 *         enabled: true
 * </pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
public class ArtifactsCollisionDiagnosisListener implements ApplicationListener<ApplicationContextInitializedEvent> {

    private static final Logger logger = getLogger(ArtifactsCollisionDiagnosisListener.class);

    /**
     * Whether to enable the Artifacts Collision diagnosis : "microsphere.spring.boot.artifacts-collision.enabled"
     */
    @ConfigurationProperty(
            type = boolean.class,
            defaultValue = "false",
            source = APPLICATION_SOURCE
    )
    public static final String ENABLED_PROPERTY_NAME = MICROSPHERE_SPRING_BOOT_PROPERTY_NAME_PREFIX + "artifacts-collision.enabled";

    /**
     * Handles the {@link ApplicationContextInitializedEvent} by diagnosing artifact collisions
     * if the feature is enabled via the {@link #ENABLED_PROPERTY_NAME} property.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   // This method is called automatically by Spring Boot when the context is initialized.
     *   // Enable diagnosis in application.properties:
     *   // microsphere.spring.boot.artifacts-collision.enabled=true
     * }</pre>
     *
     * @param event the {@link ApplicationContextInitializedEvent}
     * @throws ArtifactsCollisionException if artifact collisions are detected
     */
    @Override
    public void onApplicationEvent(ApplicationContextInitializedEvent event) throws ArtifactsCollisionException {
        if (isEnabled(event)) {
            SpringApplication springApplication = event.getSpringApplication();
            diagnose(springApplication);
        }
    }

    private boolean isEnabled(ApplicationContextInitializedEvent event) {
        ConfigurableApplicationContext context = event.getApplicationContext();
        ConfigurableEnvironment environment = context.getEnvironment();
        return environment.getProperty(ENABLED_PROPERTY_NAME, Boolean.class, false);
    }

    private void diagnose(SpringApplication springApplication) throws ArtifactsCollisionException {
        ResourceLoader resourceLoader = getResourceLoader(springApplication);
        diagnose(resourceLoader);
    }

    private void diagnose(ResourceLoader resourceLoader) throws ArtifactsCollisionException {
        Set<String> artifactsCollisionSet = diagnose(resourceLoader.getClassLoader());
        if (!artifactsCollisionSet.isEmpty()) {
            throw new ArtifactsCollisionException("Artifacts conflict. The list is as follows:" + artifactsCollisionSet, artifactsCollisionSet);
        }
    }

    /**
     * Diagnose artifact collisions by scanning the given {@link ClassLoader} for duplicate artifacts.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   ArtifactsCollisionDiagnosisListener listener = new ArtifactsCollisionDiagnosisListener();
     *   Set<String> collisions = listener.diagnose(Thread.currentThread().getContextClassLoader());
     *   if (!collisions.isEmpty()) {
     *       System.err.println("Collisions found: " + collisions);
     *   }
     * }</pre>
     *
     * @param classLoader the {@link ClassLoader} to scan for artifacts
     * @return a set of colliding artifact identifiers (e.g., "groupId:artifactId")
     */
    protected Set<String> diagnose(ClassLoader classLoader) {
        ArtifactDetector detector = new ArtifactDetector(classLoader);
        List<Artifact> artifacts = detector.detect(false);
        //  Artifacts conflict Map
        Map<String, Artifact> artifactsCollisionMap = getArtifactsCollisionMap(artifacts);
        if (!artifactsCollisionMap.isEmpty()) {
            StringJoiner stringJoiner = new StringJoiner(LINE_SEPARATOR, "-\t", "");
            logger.error("Artifacts collision detected:");
            for (Artifact artifact : artifactsCollisionMap.values()) {
                stringJoiner.add(artifact.toString());
            }
            logger.error(stringJoiner.toString());
        }
        return artifactsCollisionMap.keySet();
    }

    /**
     * Build a map of colliding artifacts from the given list. An artifact is considered colliding
     * if another artifact with the same identifier (groupId:artifactId) already exists in the list.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   ArtifactDetector detector = new ArtifactDetector(classLoader);
     *   List<Artifact> artifacts = detector.detect(false);
     *   Map<String, Artifact> collisionMap = listener.getArtifactsCollisionMap(artifacts);
     *   collisionMap.forEach((id, artifact) -> System.err.println("Collision: " + id));
     * }</pre>
     *
     * @param artifacts the list of detected {@link Artifact} instances
     * @return a map of colliding artifact identifiers to their {@link Artifact} instances
     */
    Map<String, Artifact> getArtifactsCollisionMap(List<Artifact> artifacts) {
        int size = size(artifacts);
        Map<String, Artifact> artifactsCollisionMap = newLinkedHashMap(size);
        Set<String> ids = newLinkedHashSet(size);
        for (int i = 0; i < size; i++) {
            Artifact artifact = artifacts.get(i);
            String id = buildId(artifact);
            if (!ids.add(id)) {
                artifactsCollisionMap.put(id, artifact);
            }
        }
        return artifactsCollisionMap;
    }

    private String buildId(Artifact artifact) {
        if (artifact instanceof MavenArtifact mavenArtifact) {
            return mavenArtifact.getGroupId() + ":" + mavenArtifact.getArtifactId();
        }
        return artifact.getArtifactId();
    }
}
