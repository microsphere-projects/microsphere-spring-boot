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

import java.util.Set;

/**
 * Artifacts Collision {@link RuntimeException}
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
public class ArtifactsCollisionException extends RuntimeException {

    private final Set<String> artifacts;

    /**
     * Construct a new {@link ArtifactsCollisionException} with the given message and set of colliding artifacts.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   Set<String> artifacts = Set.of("com.example:lib-a", "com.example:lib-b");
     *   throw new ArtifactsCollisionException("Duplicate artifacts found", artifacts);
     * }</pre>
     *
     * @param message   the detail message describing the collision
     * @param artifacts the set of colliding artifact identifiers
     */
    public ArtifactsCollisionException(String message, Set<String> artifacts) {
        super(message);
        this.artifacts = artifacts;
    }

    /**
     * Return the set of colliding artifact identifiers.
     *
     * <h4>Example Usage</h4>
     * <pre>{@code
     *   try {
     *       // application startup
     *   } catch (ArtifactsCollisionException e) {
     *       Set<String> collisions = e.getArtifacts();
     *       collisions.forEach(System.err::println);
     *   }
     * }</pre>
     *
     * @return the set of colliding artifact identifiers
     */
    public Set<String> getArtifacts() {
        return artifacts;
    }
}
