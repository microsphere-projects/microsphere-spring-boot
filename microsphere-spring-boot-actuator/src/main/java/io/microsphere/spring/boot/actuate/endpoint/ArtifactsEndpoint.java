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
package io.microsphere.spring.boot.actuate.endpoint;

import io.microsphere.classloading.Artifact;
import io.microsphere.classloading.ArtifactDetector;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;

import java.util.List;

/**
 * {@link Artifact Artifacts} {@link Endpoint @Endpoint}
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see Artifact
 * @see Endpoint
 * @since 1.0.0
 */
@Endpoint(id = "artifacts")
public class ArtifactsEndpoint {

    private final ArtifactDetector artifactDetector;

    /**
     * Constructs a new {@link ArtifactsEndpoint} with the given {@link ClassLoader}.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   ArtifactsEndpoint endpoint = new ArtifactsEndpoint(Thread.currentThread().getContextClassLoader());
     * }</pre>
     *
     * @param classLoader the {@link ClassLoader} used to detect artifacts
     */
    public ArtifactsEndpoint(ClassLoader classLoader) {
        this.artifactDetector = new ArtifactDetector(classLoader);
    }

    /**
     * Returns the list of detected {@link Artifact} metadata from the classpath.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   ArtifactsEndpoint endpoint = new ArtifactsEndpoint(classLoader);
     *   List<Artifact> artifacts = endpoint.getArtifactMetaInfoList();
     * }</pre>
     *
     * @return a {@link List} of detected {@link Artifact} instances
     */
    @ReadOperation
    public List<Artifact> getArtifactMetaInfoList() {
        return artifactDetector.detect(false);
    }
}
