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

import org.apache.ibatis.migration.commands.ScriptCommand;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ScriptCommandMojoTest extends AbstractMigrateTestCase {

  @Test
  @InjectMojo(goal = "script", pom = TEST_POM)
  void testScriptGoal(AbstractCommandMojo<ScriptCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MigrationsMojoExtension.setVariableValueToObject(mojo, "v1", "20100400000001");
    MigrationsMojoExtension.setVariableValueToObject(mojo, "v2", "20100400000003");
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "script", pom = TEST_POM)
  void testScriptToFileGoal(AbstractCommandMojo<ScriptCommand> mojo) throws Exception {
    Path output = Path.of("target/script_20100400000001-20100400000003.sql");

    Assertions.assertNotNull(mojo);
    MigrationsMojoExtension.setVariableValueToObject(mojo, "v1", "20100400000001");
    MigrationsMojoExtension.setVariableValueToObject(mojo, "v2", "20100400000003");
    MigrationsMojoExtension.setVariableValueToObject(mojo, "output", output.toFile());
    mojo.execute();

    Assertions.assertTrue(Files.exists(output));
  }

  @Test
  @InjectMojo(goal = "script", pom = TEST_POM)
  void testScriptPending(AbstractCommandMojo<ScriptCommand> mojo) throws Exception {
    Path output = Path.of("target/script_pending.sql");

    Assertions.assertNotNull(mojo);
    MigrationsMojoExtension.setVariableValueToObject(mojo, "v1", "pending");
    MigrationsMojoExtension.setVariableValueToObject(mojo, "output", output.toFile());
    mojo.execute();

    Assertions.assertTrue(Files.exists(output));
  }

  @Test
  @InjectMojo(goal = "script", pom = TEST_POM)
  void testScriptPendingUndo(AbstractCommandMojo<ScriptCommand> mojo) throws Exception {
    Path output = Path.of("target/script_pending_undo.sql");

    Assertions.assertNotNull(mojo);
    MigrationsMojoExtension.setVariableValueToObject(mojo, "v1", "pending_undo");
    MigrationsMojoExtension.setVariableValueToObject(mojo, "output", output.toFile());
    mojo.execute();

    Assertions.assertTrue(Files.exists(output));
  }

  @Test
  @InjectMojo(goal = "script", pom = TEST_POM)
  void testScriptGoalSkip(AbstractCommandMojo<ScriptCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MigrationsMojoExtension.setVariableValueToObject(mojo, "skip", true);
    mojo.execute();
  }

}
