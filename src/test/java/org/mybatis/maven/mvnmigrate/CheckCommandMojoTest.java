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
import org.apache.ibatis.migration.commands.UpCommand;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.plugin.MojoFailureException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CheckCommandMojoTest extends AbstractMigrateTestCase {

  private static final String CHECK_TEST_POM = "src/test/resources/unit/check-test/check-test-plugin-config.xml";

  @Test
  @Order(1)
  @InjectMojo(goal = "check", pom = CHECK_TEST_POM)
  void testCheckGoalSkip(CheckCommandMojo mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MigrationsMojoExtension.setVariableValueToObject(mojo, "skip", true);
    mojo.execute();
  }

  @Test
  @Order(2)
  @InjectMojo(goal = "check", pom = CHECK_TEST_POM)
  void testCheckGoalToString(CheckCommandMojo mojo) {
    Assertions.assertNotNull(mojo);
    Assertions.assertNotNull(mojo.toString());
    Assertions.assertFalse(mojo.toString().isEmpty());
  }

  @Test
  @Order(3)
  void testCheckGoalAfterAllMigrationsApplied(
      @InjectMojo(goal = "up", pom = CHECK_TEST_POM) AbstractCommandMojo<UpCommand> upMojo,
      @InjectMojo(goal = "check", pom = CHECK_TEST_POM) CheckCommandMojo checkMojo) throws Exception {
    Assertions.assertNotNull(upMojo);
    MigrationsMojoExtension.setVariableValueToObject(upMojo, "upSteps", null);
    upMojo.execute();

    Assertions.assertNotNull(checkMojo);
    checkMojo.execute();
  }

  @Test
  @Order(4)
  void testCheckGoalWithPendingMigrations(
      @InjectMojo(goal = "down", pom = CHECK_TEST_POM) AbstractCommandMojo<DownCommand> downMojo,
      @InjectMojo(goal = "check", pom = CHECK_TEST_POM) CheckCommandMojo checkMojo) throws Exception {
    Assertions.assertNotNull(downMojo);
    MigrationsMojoExtension.setVariableValueToObject(downMojo, "downSteps", "1");
    downMojo.execute();

    Assertions.assertNotNull(checkMojo);
    Assertions.assertThrows(MojoFailureException.class, () -> checkMojo.execute());
  }

}
