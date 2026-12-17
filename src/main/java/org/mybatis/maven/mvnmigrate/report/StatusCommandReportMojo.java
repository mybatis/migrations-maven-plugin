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

import java.io.File;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

import org.apache.ibatis.migration.Change;
import org.apache.ibatis.migration.commands.StatusCommand;
import org.apache.ibatis.migration.operations.StatusOperation;
import org.apache.ibatis.migration.options.SelectedOptions;
import org.apache.maven.doxia.sink.Sink;
import org.apache.maven.model.ReportPlugin;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;
import org.apache.maven.reporting.AbstractMavenReport;
import org.apache.maven.reporting.MavenReportException;
import org.codehaus.plexus.util.xml.Xpp3Dom;

/**
 * Generates a Maven report containing migration status information.
 */
@Mojo(name = "status-report")
public final class StatusCommandReportMojo extends AbstractMavenReport {

  private static final Path DEFAULT_REPO = Path.of(".");

  private static final String DEFAULT_ENVIRONMENT = "development";

  /**
   * Target build directory.
   */
  @Parameter(property = "project.build.directory", readonly = true)
  private File buildDirectory;

  /**
   * Skip migration actions.
   */
  @Parameter(property = "migration.skip", defaultValue = "false")
  private boolean skip;

  /**
   * Aggregate report results.
   */
  @Parameter(property = "migration.aggregate", defaultValue = "false")
  private boolean aggregate;

  @Override
  protected void executeReport(Locale locale) throws MavenReportException {
    if (aggregate && !project.isExecutionRoot()) {
      return;
    }

    if (skip && !aggregate) {
      if (this.getLog().isInfoEnabled()) {
        this.getLog().info(getBundle(locale).getString("migration.status.report.skipped"));
      }
      return;
    }

    if ("pom".equals(project.getPackaging()) && !aggregate) {
      if (this.getLog().isInfoEnabled()) {
        this.getLog().info(getBundle(locale).getString("migration.status.report.skipped.pom"));
      }
      return;
    }

    if (this.buildDirectory == null || !this.buildDirectory.exists()) {
      if (this.getLog().isInfoEnabled()) {
        this.getLog().info(getBundle(locale).getString("migration.status.report.skipped.no.target"));
      }
      return;
    }

    Map<MavenProject, List<Change>> aggregateReport = new LinkedHashMap<>();

    String pluginKey = getBundle(locale).getString("migration.plugin.key");

    for (MavenProject mavenProject : reactorProjects) {
      Map<String, ReportPlugin> reportPluginMap = mavenProject.getModel().getReporting() == null ? Map.of()
          : mavenProject.getModel().getReporting().getReportPluginsAsMap();

      ReportPlugin plugin = reportPluginMap.get(pluginKey);

      Path reactorRepo = DEFAULT_REPO;
      String reactorEnv = DEFAULT_ENVIRONMENT;
      boolean reactorForce = false;
      boolean skipStatusCommand = false;

      if (plugin != null && plugin.getConfiguration() instanceof Xpp3Dom) {
        Xpp3Dom configurationDom = (Xpp3Dom) plugin.getConfiguration();
        for (int i = 0; i < configurationDom.getChildCount(); i++) {
          Xpp3Dom child = configurationDom.getChild(i);
          String value = child.getValue();

          if (value == null) {
            continue;
          }

          switch (child.getName()) {
            case "repository":
              reactorRepo = Path.of(value);
              break;
            case "environment":
              reactorEnv = value;
              break;
            case "force":
              reactorForce = Boolean.parseBoolean(value);
              break;
            case "skip":
              skipStatusCommand = Boolean.parseBoolean(value);
              break;
            default:
              break;
          }
        }
      }

      if (skipStatusCommand) {
        continue;
      }

      final SelectedOptions options = new SelectedOptions();
      options.getPaths().setBasePath(reactorRepo.toFile());
      options.setEnvironment(reactorEnv);
      options.setForce(reactorForce);

      StatusCommand analyzer = new StatusCommand(options);
      try {
        analyzer.execute();

        StatusOperation operation = analyzer.getOperation();
        List<Change> analysis = operation.getCurrentStatus();

        aggregateReport.put(mavenProject, analysis);
      } catch (RuntimeException e) {
        throw e;
      } catch (Exception e) {
        throw new MavenReportException(getBundle(locale).getString("migration.status.report.error"), e);
      }
    }

    Sink sink = getSink();
    ResourceBundle bundle = getBundle(locale);

    MigrationStatusReportView view = new MigrationStatusReportView();
    view.generateReport(aggregateReport, sink, bundle, aggregate);
  }

  /**
   * Return the output name of the report.
   *
   * @return the output name.
   */
  @Override
  public String getOutputName() {
    return "migration-status-analysis";
  }

  /**
   * Return the name of the report.
   *
   * @param locale
   *          the report locale.
   *
   * @return the name of the report.
   */
  @Override
  public String getName(Locale locale) {
    return getBundle(locale).getString("migration.status.report.name");
  }

  /**
   * Return the description of the report.
   *
   * @param locale
   *          the report locale.
   *
   * @return the description of the report.
   */
  @Override
  public String getDescription(Locale locale) {
    return getBundle(locale).getString("migration.status.report.description");
  }

  /**
   * Return the {@link ResourceBundle} given the current locale.
   *
   * @param locale
   *          the report locale.
   *
   * @return the report resource bundle.
   */
  protected ResourceBundle getBundle(Locale locale) {
    return ResourceBundle.getBundle("migration-report", locale, this.getClass().getClassLoader());
  }

}
