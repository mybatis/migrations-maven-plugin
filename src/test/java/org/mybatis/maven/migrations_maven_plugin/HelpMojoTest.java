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
package org.mybatis.maven.migrations_maven_plugin;

import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoExtension;
import org.apache.maven.plugin.Mojo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mybatis.maven.mvnmigrate.AbstractMigrateTestCase;

class HelpMojoTest extends AbstractMigrateTestCase {

  private static final String HELP_TEST_POM = "src/test/resources/unit/help-test/help-test-plugin-config.xml";

  @Test
  @InjectMojo(goal = "help", pom = HELP_TEST_POM)
  void testHelpGoal(Mojo mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "help", pom = HELP_TEST_POM)
  void testHelpGoalWithDetail(Mojo mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "detail", true);
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "help", pom = HELP_TEST_POM)
  void testHelpGoalForSpecificGoal(Mojo mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "goal", "status");
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "help", pom = HELP_TEST_POM)
  void testHelpGoalWithCustomLineLength(Mojo mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "lineLength", 120);
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "help", pom = HELP_TEST_POM)
  void testHelpGoalWithInvalidLineLength(Mojo mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "lineLength", 0);
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "help", pom = HELP_TEST_POM)
  void testHelpGoalWithCustomIndentSize(Mojo mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "indentSize", 4);
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "help", pom = HELP_TEST_POM)
  void testHelpGoalWithDetailAndGoal(Mojo mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "detail", true);
    MojoExtension.setVariableValueToObject(mojo, "goal", "up");
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "help", pom = HELP_TEST_POM)
  void testHelpGoalWithUnknownGoal(Mojo mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "goal", "unknown-goal");
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "help", pom = HELP_TEST_POM)
  void testHelpGoalWithDetailForCheckGoal(Mojo mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "detail", true);
    MojoExtension.setVariableValueToObject(mojo, "goal", "check");
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "help", pom = HELP_TEST_POM)
  void testHelpGoalWithZeroIndentSize(Mojo mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "indentSize", 0);
    mojo.execute();
  }

}
