/*
 * ========================LICENSE_START=================================
 * flyway-core
 * ========================================================================
 * Copyright (C) 2010 - 2026 Red Gate Software Ltd
 * ========================================================================
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * =========================LICENSE_END==================================
 */
package org.flywaydb.core.internal.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.CustomLog;
import org.flywaydb.core.api.ResourceProvider;
import org.flywaydb.core.api.configuration.Configuration;
import org.flywaydb.core.api.resource.LoadableResource;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Handles parsing of delete_migrations.json file to get list of repeatable migrations to delete.
 */
@CustomLog
public class DeleteMigrationsJsonHandler {
    private static final String DEFAULT_FILE_NAME = "deleted_migrations.json";
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final ResourceProvider resourceProvider;
    private final Configuration configuration;

    public DeleteMigrationsJsonHandler(ResourceProvider resourceProvider, Configuration configuration) {
        this.resourceProvider = resourceProvider;
        this.configuration = configuration;
    }

    /**
     * Parses the delete_migrations.json file and returns the list of entries.
     * Returns empty list if file not found or invalid.
     */
    public List<DeleteMigrationEntry> parseDeleteMigrations() {
        String fileName = configuration.getDeleteMigrationsFile() != null ? configuration.getDeleteMigrationsFile() : DEFAULT_FILE_NAME;

        LoadableResource resource = resourceProvider.getResource(fileName);
        if (resource == null) {
            LOG.debug("Delete migrations file not found: " + fileName);
            return Collections.emptyList();
        }

        try {
            String content = resource.loadAsString(configuration.getEncoding());
            return objectMapper.readValue(content, new TypeReference<List<DeleteMigrationEntry>>() {});
        } catch (IOException e) {
            LOG.warn("Failed to parse delete migrations file: " + fileName, e);
            return Collections.emptyList();
        }
    }
}