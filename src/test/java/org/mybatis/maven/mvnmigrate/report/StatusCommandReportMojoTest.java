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
package org.mybatis.maven.mvnmigrate.report;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import org.apache.ibatis.migration.commands.InitializeCommand;
import org.apache.ibatis.migration.options.SelectedOptions;
import org.apache.maven.doxia.sink.Sink;
import org.apache.maven.model.ReportPlugin;
import org.apache.maven.model.Reporting;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StatusCommandReportMojoTest {

  @TempDir
  Path tempDir;

  @Test
  void testExecuteReportSkipsWhenAggregateAndNotExecutionRoot() throws Exception {
    StatusCommandReportMojo mojo = new StatusCommandReportMojo();
    MavenProject project = new MavenProject();
    project.setExecutionRoot(false);
    setField(mojo, "project", project);
    setField(mojo, "aggregate", true);

    Assertions.assertDoesNotThrow(() -> mojo.executeReport(Locale.ENGLISH));
  }

  @Test
  void testExecuteReportSkipsWhenSkipEnabled() throws Exception {
    StatusCommandReportMojo mojo = new StatusCommandReportMojo();
    MavenProject project = new MavenProject();
    project.setExecutionRoot(true);
    setField(mojo, "project", project);
    setField(mojo, "skip", true);

    Assertions.assertDoesNotThrow(() -> mojo.executeReport(Locale.ENGLISH));
  }

  @Test
  void testExecuteReportSkipsForPomPackaging() throws Exception {
    StatusCommandReportMojo mojo = new StatusCommandReportMojo();
    MavenProject project = new MavenProject();
    project.setPackaging("pom");
    setField(mojo, "project", project);

    Assertions.assertDoesNotThrow(() -> mojo.executeReport(Locale.ENGLISH));
  }

  @Test
  void testExecuteReportSkipsWhenOutputDirectoryMissing() throws Exception {
    StatusCommandReportMojo mojo = new StatusCommandReportMojo();
    MavenProject project = new MavenProject();
    project.setPackaging("jar");
    setField(mojo, "project", project);
    setField(mojo, "outputDirectory", Path.of("target/does-not-exist").toFile());

    Assertions.assertDoesNotThrow(() -> mojo.executeReport(Locale.ENGLISH));
  }

  @Test
  void testMetadataMethods() throws Exception {
    StatusCommandReportMojo mojo = new StatusCommandReportMojo();
    File outputDir = Path.of("target").toFile().getAbsoluteFile();
    setField(mojo, "outputDirectory", outputDir);

    Assertions.assertEquals("migration-status-analysis", mojo.getOutputName());
    Assertions.assertEquals("MyBatis Migration Schema", mojo.getName(Locale.ENGLISH));
    Assertions.assertEquals("MyBatis Migration Schema status of database migration",
        mojo.getDescription(Locale.ENGLISH));
    Assertions.assertEquals(outputDir.toString(), invokeMethod(mojo, "getOutputDirectory"));
  }

  @Test
  void testExecuteReportGeneratesReport() throws Exception {
    Path repository = tempDir.resolve("repository");
    Files.createDirectories(repository);

    SelectedOptions options = new SelectedOptions();
    options.getPaths().setBasePath(repository.toFile());

    new InitializeCommand(options).execute();

    Path environmentFile = repository.resolve("environments").resolve("development.properties");

    Files.writeString(environmentFile, """
        driver=org.hsqldb.jdbc.JDBCDriver
        url=jdbc:hsqldb:mem:migrations-test
        username=sa
        password=
        """);

    MavenProject project = new MavenProject();
    project.setExecutionRoot(true);
    project.setPackaging("jar");
    project.setName("test-project");

    ResourceBundle bundle = ResourceBundle.getBundle("migration-report", Locale.ENGLISH);

    Xpp3Dom configuration = new Xpp3Dom("configuration");
    addConfiguration(configuration, "repository", repository.toString());
    addConfiguration(configuration, "environment", "development");
    addConfiguration(configuration, "force", "false");
    addConfiguration(configuration, "skip", "false");

    // Exercise configuration entries without values and unknown entries.
    configuration.addChild(new Xpp3Dom("unused"));
    addConfiguration(configuration, "unknown", "value");

    ReportPlugin reportPlugin = new ReportPlugin();
    String[] pluginCoordinates = bundle.getString("migration.plugin.key").split(":");
    reportPlugin.setGroupId(pluginCoordinates[0]);
    reportPlugin.setArtifactId(pluginCoordinates[1]);
    reportPlugin.setConfiguration(configuration);

    Reporting reporting = new Reporting();
    reporting.addPlugin(reportPlugin);
    project.getModel().setReporting(reporting);

    StatusCommandReportMojo mojo = new StatusCommandReportMojo();

    Path buildDirectory = tempDir.resolve("target");
    Files.createDirectories(buildDirectory);

    setField(mojo, "project", project);
    setField(mojo, "reactorProjects", List.of(project));
    setField(mojo, "buildDirectory", buildDirectory.toFile());

    Sink sink = mock(Sink.class);

    mojo.generate(sink, null, Locale.ENGLISH);

    verify(sink).head();
    verify(sink).body();
    verify(sink, atLeastOnce()).table();
    verify(sink).flush();
    verify(sink, atLeastOnce()).close();
  }

  private static void addConfiguration(Xpp3Dom configuration, String name, String value) {
    Xpp3Dom child = new Xpp3Dom(name);
    child.setValue(value);
    configuration.addChild(child);
  }

  private static void setField(Object target, String fieldName, Object value) throws Exception {
    Class<?> type = target.getClass();

    while (type != null) {
      try {
        Field field = type.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
        return;
      } catch (NoSuchFieldException e) {
        type = type.getSuperclass();
      }
    }

    throw new NoSuchFieldException(fieldName);
  }

  private static Object invokeMethod(Object target, String methodName) throws Exception {
    Class<?> type = target.getClass();

    while (type != null) {
      try {
        Method method = type.getDeclaredMethod(methodName);
        method.setAccessible(true);
        return method.invoke(target);
      } catch (NoSuchMethodException e) {
        type = type.getSuperclass();
      }
    }

    throw new NoSuchMethodException(methodName);
  }
}
