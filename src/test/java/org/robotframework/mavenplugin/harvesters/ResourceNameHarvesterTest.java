package org.robotframework.mavenplugin.harvesters;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class ResourceNameHarvesterTest {

    @Test
    public void testHarvestResourcesSimpleNonMatching() throws Exception {
        // prepare data
        String pattern = "xxx.py";

        // do the test
        NameHarvester harv = new ResourceNameHarvester();
        Set<String> result = harv.harvest(pattern);

        // checks
        assertEquals(1, result.size());
        String r = result.iterator().next();
        assertEquals(pattern, r);
    }

    @Test
    public void testHarvestPythonResourcesLargeMatch() throws Exception {
        // prepare data
        String pattern = "*.py";

        // do the test
        NameHarvester harv = new ResourceNameHarvester();
        Set<String> result = harv.harvest(pattern);

        // checks
        assertTrue(result.size() > 1);
    }
}
