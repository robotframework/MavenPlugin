package org.robotframework.mavenplugin;

import org.apache.commons.io.FileUtils;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.plugin.Mojo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.charset.Charset;

import static org.junit.jupiter.api.Assertions.assertTrue;


@MojoTest
public class TestDocMojoTest
        extends AbstractRFMojoTestCase {

    private static final String outputDirectory = "target/robotframework/testdoc/";

    @BeforeAll
    protected static void setUp()
            throws Exception {
        File outputDir = new File(outputDirectory);
        outputDir.mkdirs();
    }

    @Test
    @InjectMojo(
            goal = "testdoc",
            pom = "src/test/resources/pom-testdoc-robotfile.xml"
    )
    public void testTestDocForTxtResource(Mojo mojo)
            throws Exception {
        executeLibdocWithPom(mojo);
        String txtResourceTestDoc = outputDirectory + "invalid.html";
        assertTrue(new File(txtResourceTestDoc).exists(), txtResourceTestDoc + " not found");
    }

    @Test
    @InjectMojo(
            goal = "testdoc",
            pom = "src/test/resources/pom-testdoc-robotfile-title.xml"
    )
    public void testTestDocForTxtResourceWithTitle(Mojo mojo)
            throws Exception {
        executeLibdocWithPom(mojo);
        String txtResourceWithTitleTestDoc = outputDirectory + "invalid_login_title.html";
        assertTrue(new File(txtResourceWithTitleTestDoc).exists(), txtResourceWithTitleTestDoc + " not found");
        String contents =  FileUtils.readFileToString(new File(txtResourceWithTitleTestDoc), Charset.defaultCharset());
        assertTrue(contents.contains("\"title\":\"Custom Title\""));
    }

    @Test
    @InjectMojo(
            goal = "testdoc",
            pom = "src/test/resources/pom-testdoc-robotfile-name.xml"
    )
    public void testTestDocForTxtResourceWithName(Mojo mojo)
            throws Exception {
        executeLibdocWithPom(mojo);
        String txtResourceWithNameTestDoc = outputDirectory + "invalid_login_name.html";
        assertTrue(new File(txtResourceWithNameTestDoc).exists(), txtResourceWithNameTestDoc + " not found");
        String contents =  FileUtils.readFileToString(new File(txtResourceWithNameTestDoc), Charset.defaultCharset());
        assertTrue(contents.contains("\"fullName\":\"Custom name\""));
    }

    @Test
    @InjectMojo(
            goal = "testdoc",
            pom = "src/test/resources/pom-testdoc-robotfile-doc.xml"
    )
    public void testTestDocForTxtResourceWithDoc(Mojo mojo)
            throws Exception {
        executeLibdocWithPom(mojo);
        String txtResourceWithDocTestDoc = outputDirectory + "invalid_login_doc.html";
        assertTrue(new File(txtResourceWithDocTestDoc).exists(), txtResourceWithDocTestDoc + " not found");
        String contents =  FileUtils.readFileToString(new File(txtResourceWithDocTestDoc), Charset.defaultCharset());
        assertTrue(contents.contains("\"doc\":\"<p>Custom documentation"));
    }
}
