package org.robotframework.mavenplugin;

import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.plugin.Mojo;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;

import static org.apache.maven.api.plugin.testing.MojoExtension.getTestFile;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasXPath;
import static org.junit.jupiter.api.Assertions.assertTrue;

@MojoTest
public class AcceptanceTestMojoTest {

    @Test
    @InjectMojo(
            goal = "acceptance-test",
            pom = "src/test/resources/pom-success.xml"
    )
    public void testShouldSucceed(Mojo mojo)
            throws Exception {
        mojo.execute();
        File xunitFile = getTestFile("TEST-robot-success.xml");
        assertTrue(xunitFile.exists(), "missing xunit test report " + xunitFile);

        Document xunit = parseDocument(xunitFile);
        assertThat(xunit, hasXPath("/testsuite[@errors='0']"));
        assertThat(xunit, hasXPath("/testsuite[@failures='0']"));
        assertThat(xunit, hasXPath("/testsuite[@tests='2']"));
    }

    @Test
    @InjectMojo(
            goal = "acceptance-test",
            pom = "src/test/resources/pom-fail.xml"
    )
    public void testShouldFail(Mojo mojo)
            throws Exception {
        mojo.execute();

        // output.xml contains failure
        File xunitFile = getTestFile("TEST-robot-fail.xml");
        assertTrue(xunitFile.exists(), "missing xunit test report " + xunitFile);

        Document xunit = parseDocument(xunitFile);

        assertThat(xunit, hasXPath("/testsuite[@failures='5']"));
        assertThat(xunit, hasXPath("/testsuite[@errors='0']"));
        assertThat(xunit, hasXPath("/testsuite[@tests='5']"));

        assertThat(xunit, hasXPath("//failure[@message = '1.0 != 2.0']"));
        assertThat(xunit, hasXPath("//failure[@message = '4.0 != 5.0']"));
        assertThat(xunit, hasXPath("//failure[@message = '5.0 != 6.0']"));
        assertThat(xunit, hasXPath("//failure[@message = '9.0 != 10.0']"));
        assertThat(xunit, hasXPath("//failure[@message = '11.0 != 12.0']"));

    }

    private Document parseDocument(File xunitFile)
            throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = documentBuilderFactory.newDocumentBuilder();
        return builder.parse(xunitFile);
    }

    @Test
    @InjectMojo(
            goal = "acceptance-test",
            pom = "src/test/resources/pom-hsqldb.xml"
    )
    public void testHsqlShouldPass(Mojo mojo)
            throws Exception {
        mojo.execute();

        File xunitFile = getTestFile("target/robotframework-reports/TEST-robot-hsqldb.xml");
        assertTrue(xunitFile.exists(), "missing xunit test report " + xunitFile);

        Document xunit = parseDocument(xunitFile);
        assertThat(xunit, hasXPath("/testsuite[@errors='0']"));
        assertThat(xunit, hasXPath("/testsuite[@failures='0']"));
    }

    @Test
    @InjectMojo(
            goal = "acceptance-test",
            pom = "src/test/resources/pom-error.xml"
    )
    public void testErrorSuiteNotFound(Mojo mojo)
            throws Exception {
        mojo.execute();
        File xunitFile = getTestFile("TEST-nothing-here.xml");
        assertTrue(xunitFile.exists(), "missing xunit test report " + xunitFile);

        Document xunit = parseDocument(xunitFile);
        assertThat(xunit, hasXPath("/testsuite[@errors='1']"));
        assertThat(xunit, hasXPath("/testsuite/testcase/error[@message = 'Invalid test data or command line options (Returncode 252).']"));
    }

    @Test
    public void testErrorInTestCase() {
        // TODO assert that xunitfile is not overwritten, if available
    }

}
