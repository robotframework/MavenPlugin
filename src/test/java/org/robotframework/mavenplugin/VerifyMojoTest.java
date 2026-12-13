package org.robotframework.mavenplugin;

import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.plugin.Mojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.apache.maven.api.plugin.testing.MojoExtension.getTestFile;
import static org.apache.maven.api.plugin.testing.MojoExtension.getVariableValueFromObject;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.fail;


@MojoTest
public class VerifyMojoTest {

    @BeforeAll
    public static void setup()
            throws Exception {
        File outputDirectory = getTestFile("target/robotframework-report");
        outputDirectory.delete();
    }

    @Test
    @InjectMojo(
            goal = "verify",
            pom = "src/test/resources/pom-success.xml"
    )
    public void testReportSuccess(VerifyMojo mojo)
            throws Exception {
        executeVerifyMojo(mojo, "/xunitresults/TEST-robot-success.xml");
    }

    @Test
    @InjectMojo(
            goal = "verify",
            pom = "src/test/resources/pom-fail.xml"
    )
    public void testReportFailure(VerifyMojo mojo)
            throws Exception {
        try {
            executeVerifyMojo(mojo, "/xunitresults/TEST-robot-fail.xml");
            fail("MojoFailureException expected");
        } catch (MojoFailureException ex) {
            assertThat(ex.getMessage(), containsString("failure"));
        }
    }

    @Test
    @InjectMojo(
            goal = "verify",
            pom = "src/test/resources/pom-error.xml"
    )
    public void testReportError(VerifyMojo mojo)
            throws Exception {
        try {
            executeVerifyMojo(mojo, "/xunitresults/TEST-nothing-here.xml");
            fail("MojoFailureException expected");
        } catch (MojoFailureException ex) {
            assertThat(ex.getMessage(), containsString("There are acceptance test failures"));
        }
    }

    private void executeVerifyMojo(VerifyMojo mojo, String xunitResult)
            throws MojoExecutionException, MojoFailureException {

        try {
            File xunitFile =
                    getVariableValueFromObject(mojo, "xunitFile");

            File outputDirectory =
                    getVariableValueFromObject(mojo, "outputDirectory");

            InputStream resultFileInputStream =
                    this.getClass().getResourceAsStream(xunitResult);

            copyXunitReport(resultFileInputStream, outputDirectory, xunitFile);
        } catch (Exception ex) {
            throw new RuntimeException("failed to prepare mojo execution", ex);
        }
        mojo.execute();
    }

    private void copyXunitReport(InputStream resultFileInput, File outputDirectory, File targetFile)
            throws IOException {
        File xunitOutput = getXunitOutput(outputDirectory, targetFile);

        OutputStream out = new FileOutputStream(xunitOutput);
        byte[] bytes = new byte[1024];
        int len;
        while (-1 != (len = resultFileInput.read(bytes))) {
            out.write(bytes, 0, len);
        }

    }

    private File getXunitOutput(File outputDirectory, File xunitFile) {
        outputDirectory.mkdirs();
        if (!xunitFile.isAbsolute())
            return new File(outputDirectory, xunitFile.getName());
        return xunitFile;
    }

}
