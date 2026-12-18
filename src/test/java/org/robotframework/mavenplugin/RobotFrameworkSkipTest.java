package org.robotframework.mavenplugin;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.robotframework.RobotFramework;

import java.io.File;
import java.lang.reflect.Field;

import static org.mockito.Mockito.mockStatic;


public class RobotFrameworkSkipTest {

    private MockedStatic<RobotFramework> robotFrameworkMock;
    private RobotFrameworkMojo robotFrameworkMojo;

    @BeforeEach
    public void setUp() {
        robotFrameworkMock = mockStatic(RobotFramework.class);
        robotFrameworkMojo = new RobotFrameworkMojo();
    }

    @AfterEach
    void teardown() {
        if (robotFrameworkMock != null) {
            robotFrameworkMock.close();
        }
    }

    @Test
    public void testSkipTests()
            throws MojoExecutionException, MojoFailureException {
        setField(robotFrameworkMojo, "skipTests", true);
        robotFrameworkMojo.execute();
        robotFrameworkMock.verifyNoInteractions();
    }

    @Test
    public void testSkip()
            throws MojoExecutionException, MojoFailureException {
        setField(robotFrameworkMojo, "skip", true);
        robotFrameworkMojo.execute();
    }

    @Test
    public void testSkipATs()
            throws MojoExecutionException, MojoFailureException {
        setField(robotFrameworkMojo, "skipATs", true);
        robotFrameworkMojo.execute();
        robotFrameworkMock.verifyNoInteractions();
    }

    @Test
    public void testSkipITs()
            throws MojoExecutionException, MojoFailureException {
        setField(robotFrameworkMojo, "skipITs", true);
        robotFrameworkMojo.execute();
        robotFrameworkMock.verifyNoInteractions();
    }

    @Test
    public void testDontSkip()
            throws MojoExecutionException, MojoFailureException {
        String testsFolder = "tests";
        setField(robotFrameworkMojo, "testCasesDirectory", new File(testsFolder));
        robotFrameworkMojo.execute();

        String[] expectedArgs = new String[]{"-x", "TEST-tests.xml", testsFolder};
        robotFrameworkMock.verify(() -> RobotFramework.run(expectedArgs));
    }

    /**
     * Reflect helper, used to substitute powermock's reflection natively
     * @param target the object
     * @param fieldName the field for reflection
     * @param value the value to be set
     */
    private static void setField(Object target, String fieldName, Object value) {
        Class<?> current = target.getClass();
        while (current != null) {
            try {
                Field field = current.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Failed to set field '" + fieldName + "'", e);
            }
        }
        throw new IllegalArgumentException("Field '" + fieldName + "' not found on " + target.getClass().getName());
    }
}
