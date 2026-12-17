/*
 *    Copyright 2010-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.maven.mvnmigrate;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;

import org.apache.maven.api.plugin.testing.MojoExtension;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class MigrationsMojoExtension extends MojoExtension implements BeforeEachCallback, AfterEachCallback {

  private static final Path INIT_MIGRATION_DB_FOLDER = Path.of("target", "init");
  private static final Path INIT_ID_PATTERN_FOLDER = Path.of("target", "init-idpattern");

  private void cleanup() throws IOException {
    deleteDir(INIT_MIGRATION_DB_FOLDER);
    deleteDir(INIT_ID_PATTERN_FOLDER);
  }

  protected static void deleteDir(Path dir) throws IOException {
    if (!Files.exists(dir)) {
      return;
    }

    Files.walkFileTree(dir, new SimpleFileVisitor<Path>() {

      @Override
      public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
        Files.delete(file);
        return FileVisitResult.CONTINUE;
      }

      @Override
      public FileVisitResult postVisitDirectory(Path directory, IOException exception) throws IOException {
        if (exception != null) {
          throw exception;
        }
        Files.delete(directory);
        return FileVisitResult.CONTINUE;
      }

    });
  }

  @Override
  public void beforeEach(ExtensionContext context) throws Exception {
    cleanup();
    super.beforeEach(context);
  }

  @Override
  public void afterEach(ExtensionContext context) throws Exception {
    try {
      super.afterEach(context);
    } finally {
      cleanup();
    }
  }

}
