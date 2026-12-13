package org.robotframework.mavenplugin;

import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.plugin.Mojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * @author g.arora@iontrading.com
 * @version $Id$
 * @since 0.7.6
 */
@MojoTest
public abstract class AbstractRFMojoTestCase {

    protected void executeLibdocWithPom(Mojo mojo) throws MojoExecutionException, MojoFailureException {
        mojo.execute();
    }

    protected void deleteDocument(String documentation) throws Exception {
        Path document = Path.of(documentation);
        if (Files.exists(document)) {
            boolean deleted = Files.deleteIfExists(document);
            if (!deleted) {
                throw new Exception("Cannot delete existing document.");
            }
        }
    }

    @Test
    @InjectMojo(goal = "libdoc", pom = "src/test/resources/pom-libdoc.xml")
    void libdocGoalExecutes(Mojo mojo) throws Exception {
        executeLibdocWithPom(mojo);
    }
}
