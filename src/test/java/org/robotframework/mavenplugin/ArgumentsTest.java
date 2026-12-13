package org.robotframework.mavenplugin;

import java.io.File;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class ArgumentsTest {

    @Test
    public void testNONEFilePathParsing() {
        Arguments args = new Arguments();
        args.addFileToArguments(new File(new File("NONE").getAbsolutePath()), "-l");
        assertEquals("NONE", args.toArray()[1]);
    }
}
