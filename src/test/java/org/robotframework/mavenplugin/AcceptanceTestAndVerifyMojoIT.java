package org.robotframework.mavenplugin;

import static org.apache.maven.api.plugin.testing.MojoExtension.getTestFile;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.executor.ExecutorHelper;
import org.apache.maven.executor.ExecutorRequest;
import org.apache.maven.executor.ExecutorResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@MojoTest
public class AcceptanceTestAndVerifyMojoIT {

    private final String PLUGIN = "org.robotframework:robotframework-maven-plugin";
    private final File testDir = getTestFile("src/test/projects/acceptance-and-verify");
    private List<String> cliOptions;

    @BeforeEach
    protected void setUp() {
        ExecutorRequest request = ExecutorRequest.mavenBuilder().cwd(testDir.toPath()).build();
        cliOptions = new ArrayList<>();
    }

    @Test
    public void testAcceptanceTestMojos()
            throws Exception {
        executeFailingGoals(PLUGIN + ":acceptance-test", PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testLibdocMojo() throws IOException {
        executeGoals(PLUGIN + ":libdoc");
        assertFilePresent("target/robotframework/libdoc/JustForIT.html");
    }

    @Test
    public void testOverrideFromCommandPrompt() throws IOException {
        cliOptions.add("-Dtests=successful*");
        executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testOverrideListsFromCommandPrompt() throws IOException {
        cliOptions.add("-Dtests=foo,successful*,bar");
        cliOptions.add("-Dsuites=foo,successful*,bar");
        executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testPomWithTestsConfigured() throws IOException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_tests_configured.xml");
        executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testVerificationIgnoresNonCritical() throws IOException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_noncritical_failures.xml");
        executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testPomWithTestsConfiguredOverridden() throws IOException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_tests_configured.xml");
        cliOptions.add("-Dtests=failing*");
        executeFailingGoals(PLUGIN + ":acceptance-test", PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testOverrideVariable() throws IOException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_tests_configured.xml");
        cliOptions.add("-Dtests=FailingBasedOnVariable");
        cliOptions.add("-Dvariables=VariableThatShouldBeOverridden:permanent,ExtraVariableFromPrompt:overridden");
        executeGoals(PLUGIN + ":acceptance-test", PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
    public void testClasspath() throws IOException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_classpaths.xml");
        executeGoals(PLUGIN + ":acceptance-test", PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-classpath-acceptance.xml");
    }

    @Test
    public void testWithoutClasspath() throws IOException {
        cliOptions.add("-f");
        cliOptions.add("pom_without_classpaths.xml");
        executeGoals(PLUGIN + ":acceptance-test", PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-classpath-acceptance.xml");
    }

    @Test
    public void testPomWithExternalRunner() throws IOException {
        cliOptions.add("-f");
        cliOptions.add("pom_with_external_runner.xml");
        executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
        assertFilePresent("target/robotframework-reports/TEST-acceptance.xml");
    }

    @Test
	public void testVerificationIsSkippedIfTestsAre() throws IOException {
		cliOptions.add("-DskipATs");
		executeGoals(PLUGIN + ":acceptance-test",PLUGIN + ":verify");
	}

    private void assertFilePresent(String file) {
        File targetFile = new File(testDir, file);
        assertTrue(targetFile.exists());
    }

    private void executeGoals(String... goals) throws IOException {
        Path baseDir = testDir.toPath();
        deleteDirectoryIfExists(baseDir.resolve("target/robotframework-reports"));
        deleteDirectoryIfExists(baseDir.resolve("target/robotframework"));

        List<String> args = new ArrayList<>();
        if (cliOptions != null) {
            args.addAll(cliOptions);
        }
        args.addAll(Arrays.asList(goals));

        ExecutorRequest request = ExecutorRequest.mavenBuilder()
                .cwd(baseDir)
                .arguments(args)
                .grabOutputAsString(true)
                .build();

        Path mavenHome = Paths.get(System.getProperty("maven.home"));
        try (ExecutorHelper executor = ExecutorHelper.forMavenInstallation(mavenHome, ExecutorHelper.Mode.AUTO)) {
            ExecutorResult result = executor.execute(request);

            result.stdOutString().ifPresent(System.out::print);
            result.stdErrString().ifPresent(System.err::print);

            if (!result.success()) {
                throw new IOException("Maven execution failed with exit code: " + result.exitCode().orElse(-1));
            }
        } catch (Exception e) {
            throw new IOException("Failed to execute Maven goals", e);
        }
    }

    private void deleteDirectoryIfExists(Path dir) throws IOException {
        if (Files.notExists(dir)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                    });
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    private void executeFailingGoals(String... goals) throws IOException {
        Path baseDir = testDir.toPath();
        deleteDirectoryIfExists(baseDir.resolve("target/robotframework-reports"));
        deleteDirectoryIfExists(baseDir.resolve("target/robotframework"));

        List<String> args = new ArrayList<>();
        if (cliOptions != null) {
            args.addAll(cliOptions);
        }
        args.addAll(Arrays.asList(goals));

        ExecutorRequest request = ExecutorRequest.mavenBuilder()
                .cwd(baseDir)
                .arguments(args)
                .grabOutputAsString(true)
                .build();

        Path mavenHome = Paths.get(System.getProperty("maven.home"));
        ExecutorResult result;
        try (ExecutorHelper executor = ExecutorHelper.forMavenInstallation(mavenHome, ExecutorHelper.Mode.AUTO)) {
            result = executor.execute(request);
        } catch (Exception e) {
            throw new IOException("Failed to execute Maven goals", e);
        }

        String stdOut = result.stdOutString().orElse("");
        String stdErr = result.stdErrString().orElse("");
        System.out.print(stdOut);
        System.err.print(stdErr);

        if (result.success()) {
            fail("verify goal should fail the build");
        }

        String combinedOutput = stdOut + System.lineSeparator() + stdErr;
        assertThat(combinedOutput, containsString("There are acceptance test failures"));
    }

}
