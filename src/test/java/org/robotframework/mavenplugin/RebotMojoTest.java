package org.robotframework.mavenplugin;

import org.apache.commons.io.FileUtils;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;

import static org.apache.maven.api.plugin.testing.MojoExtension.getTestFile;
import static org.apache.maven.api.plugin.testing.MojoExtension.getVariableValueFromObject;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasXPath;
import static org.junit.jupiter.api.Assertions.assertTrue;

@MojoTest
public class RebotMojoTest {

	@BeforeAll
	static void setup() throws Exception {
		File outputDirectory = new File("target/robotframework-reports");
		FileUtils.deleteDirectory(outputDirectory);
	}

	@Test
	@InjectMojo(
			goal = "rebot",
			pom = "src/test/resources/pom-rebot.xml"
	)
	public void testReportSuccess(RebotMojo mojo) throws Exception {
		executeRebotMojo(mojo);
		File xunitFile = getTestFile("target/robotframework-reports/rebot/TEST-robot-success.xml");
		assertTrue(xunitFile.exists(), "missing xunit test report " + xunitFile);

		Document xunit = parseDocument(xunitFile);
		assertThat(xunit, hasXPath("/testsuite[@errors='0']"));
		assertThat(xunit, hasXPath("/testsuite[@failures='0']"));
		assertThat(xunit, hasXPath("/testsuite[@tests='4']"));
	}

	@Test
	@InjectMojo(
			goal = "rebot",
			pom = "src/test/resources/pom-rebot-merged.xml"
	)
	public void testReportSuccessMerged(RebotMojo mojo) throws Exception {
		executeRebotMojo(mojo);
		File xunitFile = getTestFile("target/robotframework-reports/rebot/TEST-robot-success-merged.xml");
		assertTrue(xunitFile.exists(), "missing xunit test report " + xunitFile);

		Document xunit = parseDocument(xunitFile);
		assertThat(xunit, hasXPath("/testsuite[@errors='0']"));
		assertThat(xunit, hasXPath("/testsuite[@failures='0']"));
		//As same suite is runned twice, merge shows only 2 runs. Rebot knows that the cases 
		//area same, and includes results in the cases itself.
		assertThat(xunit, hasXPath("/testsuite[@tests='2']"));
	}
	
	private Document parseDocument(File xunitFile) throws ParserConfigurationException, SAXException, IOException {
		DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
		DocumentBuilder builder = documentBuilderFactory.newDocumentBuilder();
		Document xunit = builder.parse(xunitFile);
		return xunit;
	}

	private void executeRebotMojo(RebotMojo mojo)
            throws MojoExecutionException, MojoFailureException {
        try {
            File outputDirectory = getTestFile("src/test/resources/output-for-rebot/");
            File targetDirectory = (File) getVariableValueFromObject(mojo, "outputDirectory");
            File[] files = outputDirectory.listFiles();
            for (File file : files) {
                FileUtils.copyFileToDirectory(file, targetDirectory);
            }
        } catch (Exception ex) {
            throw new RuntimeException("failed to prepare mojo execution", ex);
        }
        mojo.execute();
    }
}
