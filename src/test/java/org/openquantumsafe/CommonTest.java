package org.openquantumsafe;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class CommonTest {

    /**
     * Test that the liboqs version is reported as MAJOR.MINOR.PATCH, with an
     * optional pre-release suffix such as -rc1
     */
    @Test
    public void testOqsVersion() {
        String version = Common.oqs_version();
        Assertions.assertNotNull(version);
        Assertions.assertTrue(version.matches("\\d+\\.\\d+\\.\\d+(-\\S+)?"),
                                "Unexpected liboqs version: " + version);
    }
}
