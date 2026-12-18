package org.robotframework.mavenplugin;

import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@MojoTest
public class RobotFrameworkMojoTest {

    @Test
    @InjectMojo(
            goal = "run",
            pom = "src/test/resources/pom-success.xml"
    )
    public void testShouldSucceed(RobotFrameworkMojo mojo)
            throws Exception {
        mojo.execute();
    }

    @Test
    @InjectMojo(
            goal = "run",
            pom = "src/test/resources/pom-runmodes.xml"
    )
    public void testRunmodesShouldWork(RobotFrameworkMojo mojo)
            throws Exception {
        mojo.execute();
    }

    @Test
    @InjectMojo(
            goal = "run",
            pom = "src/test/resources/pom-configure-runner.xml"
    )
    public void testShouldSucceedWithExternalRunner(RobotFrameworkMojo mojo)
            throws Exception {
        mojo.execute();
    }

    @Test
    @InjectMojo(
            goal = "run",
            pom = "src/test/resources/pom-fail.xml"
    )
    public void testShouldFail(RobotFrameworkMojo mojo)
            throws Exception {
        try {
            mojo.execute();
            fail("robot tests should have failed");
        } catch (MojoFailureException e) {
            assertTrue(true);
        }
    }

    @Test
    @InjectMojo(
            goal = "run",
            pom = "src/test/resources/pom-hsqldb.xml"
    )
    public void testHsqlShouldPass(RobotFrameworkMojo mojo)
            throws Exception {
        mojo.execute();
    }

    @Test
    @InjectMojo(
            goal = "run",
            pom = "src/test/resources/pom-error.xml"
    )
    public void testShouldHaveErrors(RobotFrameworkMojo mojo)
            throws Exception {
        try {
            mojo.execute();
            fail("robot tests should have errors");
        } catch (MojoExecutionException e) {
            assertTrue(true);
        }

    }

}
