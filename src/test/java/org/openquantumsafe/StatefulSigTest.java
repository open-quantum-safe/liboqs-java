package org.openquantumsafe;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Tests for stateful signature verification. Stateful signature algorithms
 * (XMSS and LMS) are disabled in liboqs by default: build liboqs with
 * -DOQS_ENABLE_SIG_STFL_XMSS=ON -DOQS_ENABLE_SIG_STFL_LMS=ON to run the tests
 * that need them.
 */
public class StatefulSigTest {

    /**
     * Known-answer test vectors from liboqs, in src/test/resources/kats/sig_stfl
     */
    private static final String[] KAT_ALGS = { "LMS_SHA256_H5_W8", "XMSS-SHA2_10_256" };

    /**
     * A public key, message and signature that verifies
     */
    private static class Kat {
        byte[] public_key;
        byte[] message;
        byte[] signature;
    }

    private static Kat loadKat(String alg_name) throws IOException {
        Map<String, byte[]> fields = new HashMap<>();
        try (InputStream in = StatefulSigTest.class.getResourceAsStream("/kats/sig_stfl/" + alg_name + ".rsp")) {
            Assertions.assertNotNull(in, "Missing test vector for " + alg_name);
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.US_ASCII));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("#") || !line.contains(" = ")) continue;
                String[] parts = line.split(" = ", 2);
                fields.put(parts[0].trim(), fromHex(parts[1].trim()));
            }
        }
        Kat kat = new Kat();
        kat.public_key = fields.get("pk");
        kat.message = fields.get("msg");
        kat.signature = fields.get("sm");
        return kat;
    }

    private static byte[] fromHex(String hex) {
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }
        return bytes;
    }

    private static void assumeEnabled(String alg_name) {
        Assumptions.assumeTrue(StatefulSigs.is_sig_enabled(alg_name),
                                alg_name + " is not enabled in liboqs");
    }

    /**
     * Test that the stateful signature algorithms are listed whether or not
     * they are enabled
     */
    @Test
    public void testSupportedStatefulSigs() {
        for (String alg_name : KAT_ALGS) {
            assertTrue(StatefulSigs.get_supported_sigs().contains(alg_name), alg_name);
            assertTrue(StatefulSigs.is_sig_supported(alg_name), alg_name);
        }
        Assertions.assertEquals(StatefulSigs.max_number_sigs(), StatefulSigs.get_supported_sigs().size());
        assertTrue(StatefulSigs.get_supported_sigs().containsAll(StatefulSigs.get_enabled_sigs()));
        assertFalse(StatefulSigs.is_sig_supported("MechanismNotSupported"));
        assertFalse(StatefulSigs.is_sig_enabled("MechanismNotSupported"));
        assertFalse(StatefulSigs.is_sig_enabled(null));
    }

    /**
     * Test that known-answer test signatures verify
     */
    @ParameterizedTest(name = "Testing {arguments}")
    @MethodSource("getKatAlgsAsStream")
    public void testVerifyKat(String alg_name) throws IOException {
        assumeEnabled(alg_name);
        Kat kat = loadKat(alg_name);
        StatefulSignature verifier = new StatefulSignature(alg_name);

        assertTrue(verifier.verify(kat.message, kat.signature, kat.public_key), alg_name);
    }

    /**
     * Test that XMSS and LMS report EUF-CMA but not SUF-CMA security, as
     * liboqs classifies them
     */
    @ParameterizedTest(name = "Testing {arguments}")
    @MethodSource("getKatAlgsAsStream")
    public void testSignatureProperties(String alg_name) {
        assumeEnabled(alg_name);
        StatefulSignature verifier = new StatefulSignature(alg_name);

        assertTrue(verifier.is_euf_cma(), alg_name);
        assertFalse(verifier.is_suf_cma(), alg_name);
    }

    /**
     * Test that a known-answer test signature does not verify for a modified
     * message
     */
    @ParameterizedTest(name = "Testing {arguments}")
    @MethodSource("getKatAlgsAsStream")
    public void testVerifyRejectsModifiedMessage(String alg_name) throws IOException {
        assumeEnabled(alg_name);
        Kat kat = loadKat(alg_name);
        StatefulSignature verifier = new StatefulSignature(alg_name);
        kat.message[0] ^= 1;

        assertFalse(verifier.verify(kat.message, kat.signature, kat.public_key), alg_name);
    }

    /**
     * Test that a modified known-answer test signature does not verify
     */
    @ParameterizedTest(name = "Testing {arguments}")
    @MethodSource("getKatAlgsAsStream")
    public void testVerifyRejectsModifiedSignature(String alg_name) throws IOException {
        assumeEnabled(alg_name);
        Kat kat = loadKat(alg_name);
        StatefulSignature verifier = new StatefulSignature(alg_name);
        kat.signature[kat.signature.length / 2] ^= 1;

        assertFalse(verifier.verify(kat.message, kat.signature, kat.public_key), alg_name);
    }

    /**
     * Test that a known-answer test signature does not verify under a modified
     * public key
     */
    @ParameterizedTest(name = "Testing {arguments}")
    @MethodSource("getKatAlgsAsStream")
    public void testVerifyRejectsModifiedPublicKey(String alg_name) throws IOException {
        assumeEnabled(alg_name);
        Kat kat = loadKat(alg_name);
        StatefulSignature verifier = new StatefulSignature(alg_name);
        kat.public_key[kat.public_key.length - 1] ^= 1;

        assertFalse(verifier.verify(kat.message, kat.signature, kat.public_key), alg_name);
    }

    /**
     * Test that every enabled stateful signature algorithm reports its key and
     * signature lengths and EUF-CMA security, and rejects an all-zero signature
     */
    @Test
    public void testAllStatefulSigsRejectZeroSignature() {
        Assumptions.assumeFalse(StatefulSigs.get_enabled_sigs().isEmpty(),
                                "No stateful signature algorithm is enabled in liboqs");
        for (String alg_name : StatefulSigs.get_enabled_sigs()) {
            StatefulSignature verifier = new StatefulSignature(alg_name);
            int pk_len = (int) verifier.get_public_key_length();
            int sig_len = (int) verifier.get_signature_length();
            assertTrue(pk_len > 0, alg_name);
            assertTrue(sig_len > 0, alg_name);
            assertTrue(verifier.is_euf_cma(), alg_name);

            assertFalse(verifier.verify("message".getBytes(), new byte[sig_len], new byte[pk_len]), alg_name);
        }
    }

    /**
     * Test that verify() rejects a public key of the wrong length
     */
    @ParameterizedTest(name = "Testing public key length offset {arguments}")
    @ValueSource(ints = {-1, 1})
    public void testVerifyWrongPublicKeyLengthExpectedException(int offset) throws IOException {
        assumeEnabled("XMSS-SHA2_10_256");
        Kat kat = loadKat("XMSS-SHA2_10_256");
        StatefulSignature verifier = new StatefulSignature("XMSS-SHA2_10_256");
        byte[] public_key = Arrays.copyOf(kat.public_key, kat.public_key.length + offset);

        RuntimeException e = Assertions.assertThrows(RuntimeException.class,
                                () -> verifier.verify(kat.message, kat.signature, public_key));
        Assertions.assertEquals("Incorrect public key length", e.getMessage());
    }

    /**
     * Test that verify() rejects a signature longer than the algorithm's
     * signatures
     */
    @Test
    public void testVerifySignatureTooLongExpectedException() throws IOException {
        assumeEnabled("XMSS-SHA2_10_256");
        Kat kat = loadKat("XMSS-SHA2_10_256");
        StatefulSignature verifier = new StatefulSignature("XMSS-SHA2_10_256");
        byte[] signature = Arrays.copyOf(kat.signature, kat.signature.length + 1);

        RuntimeException e = Assertions.assertThrows(RuntimeException.class,
                                () -> verifier.verify(kat.message, signature, kat.public_key));
        Assertions.assertEquals("Incorrect signature length", e.getMessage());
    }

    /**
     * Test that native verification refuses a public key too short to read
     * from, and message or signature lengths longer than their arrays
     */
    @Test
    public void testNativeVerifyRejectsShortBuffers() throws Exception {
        assumeEnabled("XMSS-SHA2_10_256");
        Kat kat = loadKat("XMSS-SHA2_10_256");
        StatefulSignature verifier = new StatefulSignature("XMSS-SHA2_10_256");
        Method verify = StatefulSignature.class.getDeclaredMethod("verify",
                            byte[].class, long.class, byte[].class, long.class, byte[].class);
        verify.setAccessible(true);
        byte[] msg = kat.message;
        byte[] sig = kat.signature;
        byte[] pk = kat.public_key;

        assertFalse((boolean) verify.invoke(verifier, msg, (long) msg.length + 1, sig, (long) sig.length, pk));
        assertFalse((boolean) verify.invoke(verifier, msg, (long) msg.length, sig, (long) sig.length + 1, pk));
        assertFalse((boolean) verify.invoke(verifier, msg, (long) msg.length, sig, (long) sig.length,
                                            Arrays.copyOf(pk, pk.length - 1)));
        assertFalse((boolean) verify.invoke(verifier, msg, -1L, sig, (long) sig.length, pk));
        assertFalse((boolean) verify.invoke(verifier, msg, (long) msg.length, sig, -1L, pk));
        assertTrue((boolean) verify.invoke(verifier, msg, (long) msg.length, sig, (long) sig.length, pk));
    }

    /**
     * Test that print_details() reports the algorithm details
     */
    @Test
    public void testPrintDetails() {
        assumeEnabled("XMSS-SHA2_10_256");
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
        try {
            new StatefulSignature("XMSS-SHA2_10_256").print_details();
        } finally {
            System.setOut(original);
        }
        String details = captured.toString();
        assertTrue(details.contains("Name: XMSS-SHA2_10_256"), details);
        assertTrue(details.contains("Length public key (bytes): 68"), details);
        assertTrue(details.contains("Maximum length signature (bytes): 2500"), details);
    }

    /**
     * Test that disposing of a stateful signature twice is harmless
     */
    @Test
    public void testDisposeTwice() {
        assumeEnabled("XMSS-SHA2_10_256");
        StatefulSignature verifier = new StatefulSignature("XMSS-SHA2_10_256");

        verifier.dispose_sig();
        verifier.dispose_sig();
    }

    /**
     * Test that a stateful signature cannot be used after it has been disposed of
     */
    @Test
    public void testUseAfterDisposeExpectedException() throws IOException {
        assumeEnabled("XMSS-SHA2_10_256");
        Kat kat = loadKat("XMSS-SHA2_10_256");
        StatefulSignature verifier = new StatefulSignature("XMSS-SHA2_10_256");

        verifier.dispose_sig();

        assertDisposed(() -> verifier.verify(kat.message, kat.signature, kat.public_key));
        assertDisposed(() -> verifier.get_public_key_length());
        assertDisposed(() -> verifier.get_signature_length());
        assertDisposed(() -> verifier.is_euf_cma());
        assertDisposed(() -> verifier.is_suf_cma());
        assertDisposed(() -> verifier.print_signature());
        assertDisposed(() -> verifier.print_details());
    }

    private static void assertDisposed(Executable executable) {
        IllegalStateException e = Assertions.assertThrows(IllegalStateException.class, executable);
        Assertions.assertEquals("StatefulSignature has been disposed", e.getMessage());
    }

    /**
     * Test the MechanismNotSupported Exception
     */
    @Test
    public void testUnsupportedExpectedException() {
        Assertions.assertThrows(MechanismNotSupportedError.class, () -> new StatefulSignature("MechanismNotSupported"));
    }

    /**
     * Test that a null algorithm name is rejected like an unsupported one
     */
    @Test
    public void testNullNameExpectedException() {
        Assertions.assertThrows(MechanismNotSupportedError.class, () -> new StatefulSignature(null));
    }

    /**
     * Test the MechanismNotEnabled Exception, when liboqs was built with some
     * stateful signature algorithm disabled
     */
    @Test
    public void testNotEnabledExpectedException() {
        String disabled = StatefulSigs.get_supported_sigs().stream()
                            .filter(alg_name -> !StatefulSigs.is_sig_enabled(alg_name))
                            .findFirst().orElse(null);
        Assumptions.assumeTrue(disabled != null, "All stateful signature algorithms are enabled");

        Assertions.assertThrows(MechanismNotEnabledError.class, () -> new StatefulSignature(disabled));
    }

    private static Stream<String> getKatAlgsAsStream() {
        return Arrays.stream(KAT_ALGS);
    }
}
