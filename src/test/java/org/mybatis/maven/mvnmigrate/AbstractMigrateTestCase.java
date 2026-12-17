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

import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.commons.io.FileUtils;
import org.apache.ibatis.migration.commands.InitializeCommand;
import org.apache.maven.api.plugin.testing.MojoExtension;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MojoExtension.class)
public abstract class AbstractMigrateTestCase {

  protected static final String TEST_POM = "src/test/resources/unit/basic-test/basic-test-plugin-config.xml";

  protected void initEnvironment(AbstractCommandMojo<InitializeCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);

    Path repository = Path.of("target", "init");

    if (Files.exists(repository)) {
      FileUtils.deleteDirectory(repository.toFile());
    }

    MojoExtension.setVariableValueToObject(mojo, "repository", repository.toFile());

    mojo.execute();

    Assertions.assertTrue(Files.exists(repository));
  }

}
