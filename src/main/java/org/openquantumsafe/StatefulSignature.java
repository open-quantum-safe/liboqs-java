package org.openquantumsafe;

/**
 * \brief Stateful Signature Mechanisms (XMSS and LMS), for verification only.
 *
 * liboqs-java does not wrap stateful key generation or signing: a stateful
 * secret key must never be used to sign twice in the same state, which needs
 * careful state management outside the scope of this wrapper. liboqs also
 * disables these algorithms by default: build liboqs with
 * -DOQS_ENABLE_SIG_STFL_XMSS=ON and/or -DOQS_ENABLE_SIG_STFL_LMS=ON to enable
 * them.
 */
public class StatefulSignature {

    static {
        Common.loadNativeLibrary();
    }

    /**
     * \brief Stateful signature algorithm details
     */
    class StatefulSignatureDetails {

        String method_name;
        String alg_version;
        boolean is_euf_cma;
        boolean is_suf_cma;
        long length_public_key;
        long max_length_signature;

        /**
         * \brief Print stateful signature algorithm details
         */
        void printStatefulSignature() {
            System.out.println("Stateful Signature Details:" +
                "\n  Name: " + this.method_name +
                "\n  Version: " + this.alg_version +
                "\n  Is EUF-CMA: " + this.is_euf_cma +
                "\n  Is SUF-CMA: " + this.is_suf_cma +
                "\n  Length public key (bytes): " + this.length_public_key +
                "\n  Maximum length signature (bytes): " + this.max_length_signature
            );
        }

    }

    /**
     * Keep native pointer for Java to remember which C memory it is managing.
     */
    private long native_sig_stfl_handle_;

    /**
     * Private object that has the stateful signature details.
     */
    private StatefulSignatureDetails alg_details_;

    /**
     * \brief Constructs an instance of oqs::StatefulSignature
     * \param alg_name Cryptographic algorithm method_name
     */
    public StatefulSignature(String alg_name) throws RuntimeException {
        // stateful signature not enabled
        if (!StatefulSigs.is_sig_enabled(alg_name)) {
            // perhaps it's supported
            if (StatefulSigs.is_sig_supported(alg_name)) {
                throw new MechanismNotEnabledError(alg_name);
            } else {
                throw new MechanismNotSupportedError(alg_name);
            }
        }
        create_sig_stfl_new(alg_name);
        alg_details_ = get_sig_stfl_details();
    }

    /**
     * \brief Wrapper for OQS_API OQS_SIG_STFL *OQS_SIG_STFL_new(const char *method_name);
     * Calls OQS_SIG_STFL_new and stores return value to native_sig_stfl_handle_.
     */
    private native void create_sig_stfl_new(String method_name);

    /**
     * \brief Wrapper for OQS_API void OQS_SIG_STFL_free(OQS_SIG_STFL *sig);
     * Frees an OQS_SIG_STFL object that was constructed by OQS_SIG_STFL_new.
     */
    private native void free_sig_stfl();

    /**
     * \brief Initialize and fill a StatefulSignatureDetails object from the
     * native C struct pointed by native_sig_stfl_handle_.
     */
    private native StatefulSignatureDetails get_sig_stfl_details();

    /**
     * \brief Wrapper for OQS_API OQS_STATUS OQS_SIG_STFL_verify(const OQS_SIG_STFL *sig,
     *                                              const uint8_t *message,
     *                                              size_t message_len,
     *                                              const uint8_t *signature,
     *                                              size_t signature_len,
     *                                              const uint8_t *public_key);
     * \param message
     * \param message_len
     * \param signature
     * \param signature_len
     * \param public_key
     * \return True if the signature is valid, false otherwise
     */
    private native boolean verify(byte[] message, long message_len,
                                  byte[] signature, long signature_len,
                                  byte[] public_key);

    /**
     * \brief Invoke native free_sig_stfl
     */
    public void dispose_sig() {
        free_sig_stfl();
    }

    /**
     * \brief Throw IllegalStateException if dispose_sig() has freed the native
     * object.
     */
    private void check_not_disposed() throws IllegalStateException {
        if (native_sig_stfl_handle_ == 0) {
            throw new IllegalStateException("StatefulSignature has been disposed");
        }
    }

    /**
     * \brief Return the length of public keys, in bytes
     */
    public long get_public_key_length() {
        check_not_disposed();
        return alg_details_.length_public_key;
    }

    /**
     * \brief Return the length of signatures, in bytes
     */
    public long get_signature_length() {
        check_not_disposed();
        return alg_details_.max_length_signature;
    }

    /**
     * \brief Return whether the algorithm is existentially unforgeable under
     * chosen message attack (EUF-CMA)
     */
    public boolean is_euf_cma() {
        check_not_disposed();
        return alg_details_.is_euf_cma;
    }

    /**
     * \brief Return whether the algorithm is strongly unforgeable under chosen
     * message attack (SUF-CMA)
     */
    public boolean is_suf_cma() {
        check_not_disposed();
        return alg_details_.is_suf_cma;
    }

    /**
     * \brief Invoke native verify method
     * \param message
     * \param signature
     * \param public_key
     * \return True if the signature is valid, false otherwise
     */
    public boolean verify(byte[] message, byte[] signature, byte[] public_key)
                                                    throws RuntimeException {
        check_not_disposed();
        if (public_key.length != alg_details_.length_public_key) {
            throw new RuntimeException("Incorrect public key length");
        }
        if (signature.length > alg_details_.max_length_signature) {
            throw new RuntimeException("Incorrect signature length");
        }

        return verify(message, message.length, signature, signature.length, public_key);
    }

    /**
     * \brief Print stateful signature algorithm name
     */
    public void print_signature() {
        check_not_disposed();
        System.out.println("Stateful Signature: " + alg_details_.method_name);
    }

    /**
     * \brief Print stateful signature algorithm details
     */
    public void print_details() {
        check_not_disposed();
        alg_details_.printStatefulSignature();
    }

}
