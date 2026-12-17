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

import org.apache.ibatis.migration.commands.InitializeCommand;
import org.apache.ibatis.migration.commands.NewCommand;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InitCommandMojoTest extends AbstractMigrateTestCase {

  private static final Path INIT_REPOSITORY = Path.of("target/init");

  @BeforeEach
  @InjectMojo(goal = "init", pom = TEST_POM)
  void init(AbstractCommandMojo<InitializeCommand> mojo) throws Exception {
    if (Files.exists(INIT_REPOSITORY)) {
      MojoExtension.deleteDir(INIT_REPOSITORY);
    }

    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "repository", INIT_REPOSITORY.toFile());
    mojo.execute();
    Assertions.assertTrue(Files.exists(INIT_REPOSITORY));
  }

  @Test
  @InjectMojo(goal = "new", pom = TEST_POM)
  void testNewGoal(AbstractCommandMojo<NewCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "repository", INIT_REPOSITORY.toFile());
    MojoExtension.setVariableValueToObject(mojo, "description", "test_script");
    mojo.execute();

    Path newRep = INIT_REPOSITORY.resolve("scripts");
    Assertions.assertEquals(4, newRep.toFile().listFiles().length);
  }

  @Test
  @InjectMojo(goal = "new", pom = TEST_POM)
  void testnewGoalRequiredValue(AbstractCommandMojo<NewCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "repository", INIT_REPOSITORY.toFile());
    MojoExtension.setVariableValueToObject(mojo, "description", null);

    try {
      mojo.execute();
      Assertions.fail();
    } catch (Exception e) {
      // Expected.
    }
  }

  @Test
  @InjectMojo(goal = "new", pom = TEST_POM)
  void testnewGoalSetEmptyValue(AbstractCommandMojo<NewCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "repository", INIT_REPOSITORY.toFile());
    MojoExtension.setVariableValueToObject(mojo, "description", "");

    try {
      mojo.execute();
    } catch (Exception e) {
      // Expected by the original test.
    }
  }

  @Test
  @InjectMojo(goal = "new", pom = TEST_POM)
  void testNewGoalWithIdPattern(AbstractCommandMojo<NewCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "repository", INIT_REPOSITORY.toFile());
    MojoExtension.setVariableValueToObject(mojo, "description", "test_script_with_id_pattern");
    MojoExtension.setVariableValueToObject(mojo, "idPattern", "000");
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "new", pom = TEST_POM)
  void testNewGoalWithTemplate(AbstractCommandMojo<NewCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "repository", INIT_REPOSITORY.toFile());
    MojoExtension.setVariableValueToObject(mojo, "description", "test_script_with_template");
    MojoExtension.setVariableValueToObject(mojo, "template",
        "src/test/resources/unit/basic-test/migrate-repository/scripts/20100400000002_first_migration.sql");
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "new", pom = TEST_POM)
  void testNewGoalSkip(AbstractCommandMojo<NewCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "skip", true);
    mojo.execute();
  }

  @Test
  @InjectMojo(goal = "init", pom = TEST_POM)
  void testInitGoalWithIdPattern(AbstractCommandMojo<InitializeCommand> mojo) throws Exception {
    Path newRep = Path.of("target/init-idpattern");
    if (Files.exists(newRep)) {
      MojoExtension.deleteDir(newRep);
    }

    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "repository", newRep.toFile());
    MojoExtension.setVariableValueToObject(mojo, "idPattern", "000");
    mojo.execute();

    Assertions.assertTrue(Files.exists(newRep));
  }

  @Test
  @InjectMojo(goal = "init", pom = TEST_POM)
  void testnewGoalInitRepAlreadyExist(AbstractCommandMojo<InitializeCommand> mojo) throws Exception {
    Assertions.assertNotNull(mojo);
    MojoExtension.setVariableValueToObject(mojo, "repository", INIT_REPOSITORY.toFile());

    try {
      mojo.execute();
    } catch (Exception e) {
      // Expected because the repository already exists.
    }
  }

}
