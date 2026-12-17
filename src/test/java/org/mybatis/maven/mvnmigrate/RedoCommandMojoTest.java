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

import org.apache.ibatis.migration.commands.InitializeCommand;
import org.apache.ibatis.migration.commands.RedoCommand;
import org.apache.ibatis.migration.commands.UpCommand;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RedoCommandMojoTest extends AbstractMigrateTestCase {

  @BeforeEach
  @InjectMojo(goal = "init", pom = TEST_POM)
  void init(AbstractCommandMojo<InitializeCommand> mojo) throws Exception {
    initEnvironment(mojo);
  }

  @Test
  void testRedoGoalSkip(@InjectMojo(goal = "redo", pom = TEST_POM) AbstractCommandMojo<RedoCommand> mojo)
      throws Exception {
    Assertions.assertNotNull(mojo);
    MigrationsMojoExtension.setVariableValueToObject(mojo, "skip", true);
    mojo.execute();
  }

  @Test
  void testRedoGoal(@InjectMojo(goal = "up", pom = TEST_POM) AbstractCommandMojo<UpCommand> upMojo,
      @InjectMojo(goal = "redo", pom = TEST_POM) AbstractCommandMojo<RedoCommand> redoMojo) throws Exception {
    Assertions.assertNotNull(upMojo);
    MigrationsMojoExtension.setVariableValueToObject(upMojo, "upSteps", "1");
    upMojo.execute();

    Assertions.assertNotNull(redoMojo);
    redoMojo.execute();
  }

  @Test
  void testRedoGoalWithSteps(@InjectMojo(goal = "up", pom = TEST_POM) AbstractCommandMojo<UpCommand> upMojo,
      @InjectMojo(goal = "redo", pom = TEST_POM) AbstractCommandMojo<RedoCommand> redoMojo) throws Exception {
    Assertions.assertNotNull(upMojo);
    MigrationsMojoExtension.setVariableValueToObject(upMojo, "upSteps", "1");
    upMojo.execute();

    Assertions.assertNotNull(redoMojo);
    MigrationsMojoExtension.setVariableValueToObject(redoMojo, "redoSteps", "1");
    redoMojo.execute();
  }

}
