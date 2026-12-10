package org.openquantumsafe;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

// import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SigTest {

    private final byte[] message = "This is the message to sign".getBytes();
    // The ML-DSA-*-extmu variants sign an externally computed 64-byte mu
    // instead of the message itself
    private final byte[] mu = Rand.randombytes(64);
    private static ArrayList<String> enabled_sigs;

    /**
     * Before running the tests, get a list of enabled Sigs
     */
    @BeforeAll
    public static void init(){
        System.out.println("Initialize list of enabled Signatures");
        enabled_sigs = Sigs.get_enabled_sigs();
        System.out.println("Enabled signatures: [" + enabled_sigs + "]" );
    }

    /**
     * Test all enabled Sigs
     */
    @ParameterizedTest(name = "Testing {arguments}")
    @MethodSource("getEnabledSigsAsStream")
    public void testAllSigs(String sig_name) {
        StringBuilder sb = new StringBuilder();
        sb.append(sig_name);
        sb.append(String.format("%1$" + (40 - sig_name.length()) + "s", ""));

        // Create signer and verifier
        Signature signer = new Signature(sig_name);
        Signature verifier = new Signature(sig_name);

        // Generate signer key pair
        byte[] signer_public_key = signer.generate_keypair();

        byte[] to_sign = sig_name.endsWith("-extmu") ? mu : message;

        // Sign the message
        byte[] signature = signer.sign(to_sign);

        // Verify the signature
        boolean is_valid = verifier.verify(to_sign, signature, signer_public_key);

        assertTrue(is_valid, sig_name);

        // If successful print Sig name, otherwise an exception will be thrown
        sb.append("\033[0;32m").append("PASSED").append("\033[0m");
        System.out.println(sb.toString());
    }
    
    /**
     * Test that disposing of a Sig twice is harmless
     */
    @Test
    public void testDisposeSigTwice() {
        Signature signer = new Signature("ML-DSA-44");
        signer.generate_keypair();

        signer.dispose_sig();
        signer.dispose_sig();
    }

    /**
     * Test that a Sig cannot be used after it has been disposed of
     */
    @Test
    public void testUseAfterDisposeSigExpectedException() {
        byte[] context = "01234567890".getBytes();
        Signature signer = new Signature("ML-DSA-44");
        byte[] signer_public_key = signer.generate_keypair();
        byte[] signature = signer.sign(message);

        signer.dispose_sig();

        assertDisposed(() -> signer.generate_keypair());
        assertDisposed(() -> signer.sign(message));
        assertDisposed(() -> signer.verify(message, signature, signer_public_key));
        assertDisposed(() -> signer.sign(message, context));
        assertDisposed(() -> signer.verify(message, signature, context, signer_public_key));
        assertDisposed(() -> signer.export_public_key());
        assertDisposed(() -> signer.export_secret_key());
        assertDisposed(() -> signer.print_signature());
        assertDisposed(() -> signer.print_details());
    }

    private static void assertDisposed(Executable executable) {
        IllegalStateException e = Assertions.assertThrows(IllegalStateException.class, executable);
        Assertions.assertEquals("Signature has been disposed", e.getMessage());
    }

    /**
     * Test which algorithms report context string support
     */
    @Test
    public void testSupportsCtxStr() {
        assertTrue(Sigs.supports_ctx_str("ML-DSA-44"));
        assertFalse(Sigs.supports_ctx_str("Falcon-512"));
        assertFalse(Sigs.supports_ctx_str("MechanismNotSupported"));
        assertFalse(Sigs.supports_ctx_str(null));
    }

    /**
     * Test the security properties and context string support reported by a
     * Signature instance
     */
    @Test
    public void testSignatureProperties() {
        Signature ml_dsa = new Signature("ML-DSA-44");
        assertTrue(ml_dsa.is_euf_cma());
        assertTrue(ml_dsa.is_suf_cma());
        assertTrue(ml_dsa.supports_ctx_str());

        Signature falcon = new Signature("Falcon-512");
        assertTrue(falcon.is_euf_cma());
        assertFalse(falcon.is_suf_cma());
        assertFalse(falcon.supports_ctx_str());
    }

    /**
     * Test that print_details() labels the signature properties correctly
     */
    @Test
    public void testPrintDetailsReportsSignatureProperties() {
        String details = captureStdout(() -> new Signature("Falcon-512").print_details());
        assertTrue(details.contains("Is EUF-CMA: true"), details);
        assertTrue(details.contains("Is SUF-CMA: false"), details);
        assertTrue(details.contains("Supports context string: false"), details);
        assertFalse(details.contains("IND-CCA"), details);
    }

    /**
     * Test that signing with a context string fails for an algorithm that does
     * not support context strings
     */
    @Test
    public void testContextUnsupportedExpectedException() {
        Signature signer = new Signature("Falcon-512");
        signer.generate_keypair();

        RuntimeException e = Assertions.assertThrows(RuntimeException.class,
                                () -> signer.sign(message, "01234567890".getBytes()));
        Assertions.assertEquals("Cannot sign message", e.getMessage());
    }

    /**
     * Test Sigs with context.
     */
    @ParameterizedTest(name = "Testing {arguments}")
    @MethodSource("getContextSupportedAlgsAsStream")
    public void testSigsWithContext(String sig_name) {
    	byte[] context = "01234567890".getBytes();
        StringBuilder sb = new StringBuilder();
        sb.append(sig_name);
        sb.append(String.format("%1$" + (40 - sig_name.length()) + "s", ""));

        // Create signer and verifier
        Signature signer = new Signature(sig_name);
        Signature verifier = new Signature(sig_name);

         // Generate signer key pair
        byte[] signer_public_key = signer.generate_keypair();

        byte[] to_sign = sig_name.endsWith("-extmu") ? mu : message;

        // Sign the message
        byte[] signature = signer.sign(to_sign, context);

        // Verify the signature
        boolean is_valid = verifier.verify(to_sign, signature, context, signer_public_key);
        assertTrue(is_valid, sig_name);
        
        // If successful print Sig name, otherwise an exception will be thrown
        sb.append("\033[0;32m").append("PASSED").append("\033[0m");
        System.out.println(sb.toString());
    }

    /**
     * Test that a null context means no context
     */
    @ParameterizedTest(name = "Testing {arguments}")
    @MethodSource("getContextSupportedAlgsAsStream")
    public void testSigsWithNullContext(String sig_name) {
        byte[] context = "01234567890".getBytes();

        // Create signer and verifier
        Signature signer = new Signature(sig_name);
        Signature verifier = new Signature(sig_name);

        // Generate signer key pair
        byte[] signer_public_key = signer.generate_keypair();

        byte[] to_sign = sig_name.endsWith("-extmu") ? mu : message;

        // A null context signature verifies as a signature without context
        byte[] signature = signer.sign(to_sign, null);
        assertTrue(verifier.verify(to_sign, signature, signer_public_key), sig_name);
        assertTrue(verifier.verify(to_sign, signature, null, signer_public_key), sig_name);

        // A signature with a context does not verify under a null context
        byte[] context_signature = signer.sign(to_sign, context);
        assertFalse(verifier.verify(to_sign, context_signature, null, signer_public_key), sig_name);
    }

    /**
     * Test that a failed signing operation is reported as such. ML-DSA and
     * SLH-DSA limit the context to 255 bytes.
     */
    @ParameterizedTest(name = "Testing {arguments}")
    @MethodSource("getContextSupportedAlgsAsStream")
    public void testContextTooLongExpectedException(String sig_name) {
        Signature signer = new Signature(sig_name);
        signer.generate_keypair();

        byte[] to_sign = sig_name.endsWith("-extmu") ? mu : message;

        RuntimeException e = Assertions.assertThrows(RuntimeException.class,
                                () -> signer.sign(to_sign, new byte[256]));
        Assertions.assertEquals("Cannot sign message", e.getMessage());
    }

    /**
     * Test the MechanismNotSupported Exception
     */
    @Test
    public void testUnsupportedSigExpectedException() {
        Assertions.assertThrows(MechanismNotSupportedError.class, () -> new Signature("MechanismNotSupported"));
    }

    /**
     * Test that a null algorithm name is rejected like an unsupported one
     */
    @Test
    public void testNullSigNameExpectedException() {
        Assertions.assertThrows(MechanismNotSupportedError.class, () -> new Signature(null));
    }

    /**
     * Test that a null algorithm name leaves the existing mechanism in place
     */
    @Test
    public void testCreateSigNewWithNullName() {
        Signature signer = new Signature("ML-DSA-44");
        byte[] signer_public_key = signer.generate_keypair();

        signer.create_sig_new(null);

        assertTrue(signer.verify(message, signer.sign(message), signer_public_key));
    }

    /**
     * Test that generate_keypair() produces a usable key pair when the secret
     * key passed to the constructor has the wrong length. ML-DSA-44 secret
     * keys are 2560 bytes long.
     */
    @ParameterizedTest(name = "Testing secret key length {arguments}")
    @ValueSource(ints = {0, 32, 4096})
    public void testGenerateKeypairWithWrongLengthSecretKey(int secret_key_len) {
        Signature signer = new Signature("ML-DSA-44", new byte[secret_key_len]);
        byte[] signer_public_key = signer.generate_keypair();

        assertTrue(signer.verify(message, signer.sign(message), signer_public_key));
    }

    /**
     * Test that native keypair generation refuses key buffers too short to
     * hold the keys instead of writing past their end
     */
    @Test
    public void testNativeGenerateKeypairRejectsShortBuffers() throws Exception {
        Signature signer = new Signature("ML-DSA-44");
        int pk_len = signer.export_public_key().length;
        int sk_len = signer.export_secret_key().length;
        Method generate_keypair = Signature.class.getDeclaredMethod(
                                    "generate_keypair", byte[].class, byte[].class);
        generate_keypair.setAccessible(true);

        Assertions.assertEquals(-1, (int) generate_keypair.invoke(signer, new byte[pk_len - 1], new byte[sk_len]));
        Assertions.assertEquals(-1, (int) generate_keypair.invoke(signer, new byte[pk_len], new byte[sk_len - 1]));
        Assertions.assertEquals(0, (int) generate_keypair.invoke(signer, new byte[pk_len], new byte[sk_len]));
    }

    /**
     * Method to convert the list of Sigs to a stream for input to testAllSigs
     */
    private static Stream<String> getEnabledSigsAsStream() {
        return enabled_sigs.parallelStream();
    }

    /**
     * Method to convert the list of enabled Sigs that support context strings
     * to a stream for input to the context tests
     */
    private static Stream<String> getContextSupportedAlgsAsStream() {
        return Sigs.get_enabled_sigs().stream()
                .filter(Sigs::supports_ctx_str)
                .collect(Collectors.toList())
                .parallelStream();
    }

    /**
     * Run an action and return what it printed to standard output
     */
    private static String captureStdout(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return captured.toString();
    }
}
