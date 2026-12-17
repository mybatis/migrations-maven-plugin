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

import org.apache.ibatis.migration.commands.DownCommand;
import org.apache.ibatis.migration.commands.PendingCommand;
import org.apache.ibatis.migration.commands.UpCommand;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PendingCommandMojoTest extends AbstractMigrateTestCase {

  @BeforeEach
  @InjectMojo(goal = "init", pom = TEST_POM)
  void init(AbstractCommandMojo<org.apache.ibatis.migration.commands.InitializeCommand> mojo) throws Exception {
    initEnvironment(mojo);
  }

  @Test
  void testUpPendingDownAllDown(@InjectMojo(goal = "up", pom = TEST_POM) AbstractCommandMojo<UpCommand> upMojo,
      @InjectMojo(goal = "pending", pom = TEST_POM) AbstractCommandMojo<PendingCommand> pendingMojo,
      @InjectMojo(goal = "down", pom = TEST_POM) AbstractCommandMojo<DownCommand> downMojo,
      @InjectMojo(goal = "down", pom = TEST_POM) AbstractCommandMojo<DownCommand> allDownMojo) throws Exception {

    Assertions.assertNotNull(upMojo);
    MigrationsMojoExtension.setVariableValueToObject(upMojo, "upSteps", null);
    upMojo.execute();

    Assertions.assertNotNull(pendingMojo);
    pendingMojo.execute();

    Assertions.assertNotNull(downMojo);
    MigrationsMojoExtension.setVariableValueToObject(downMojo, "downSteps", "1");
    downMojo.execute();

    Assertions.assertNotNull(allDownMojo);
    MigrationsMojoExtension.setVariableValueToObject(allDownMojo, "downSteps", "ALL");
    allDownMojo.execute();
  }

  @Test
  @InjectMojo(goal = "down", pom = TEST_POM)
  void testDownGoalSkip(AbstractCommandMojo<DownCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MigrationsMojoExtension.setVariableValueToObject(mojo, "skip", true);
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "down", pom = TEST_POM)
  void testDownGoalDefaultSteps(AbstractCommandMojo<DownCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MigrationsMojoExtension.setVariableValueToObject(mojo, "downSteps", null);
    mojo.execute();
  }

}
