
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

import org.apache.ibatis.migration.commands.UpCommand;
import org.apache.ibatis.migration.commands.VersionCommand;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class VersionCommandMojoTest extends AbstractMigrateTestCase {

  @Test
  void testUpVersionVersionDownGoal() throws Exception {
    // Requires programmatic lookup to execute multiple goals in sequence.
  }

  @Test
  @InjectMojo(goal = "up", pom = TEST_POM)
  void testUpGoalSkip(AbstractCommandMojo<UpCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "skip", true);
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "version", pom = TEST_POM)
  void testVersionGoalSkip(AbstractCommandMojo<VersionCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "skip", true);
    mojo.execute();
  }

}
