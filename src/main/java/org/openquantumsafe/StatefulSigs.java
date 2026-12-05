package org.openquantumsafe;

import java.util.ArrayList;

/**
 * \brief Stateful signatures singleton class.
 * Singleton class, contains details about supported/enabled stateful signature
 * mechanisms (XMSS and LMS). liboqs disables these by default: build liboqs
 * with -DOQS_ENABLE_SIG_STFL_XMSS=ON and/or -DOQS_ENABLE_SIG_STFL_LMS=ON to
 * enable them.
 */
public class StatefulSigs {

    static {
        Common.loadNativeLibrary();
    }

    /**
     * The single StatefulSigs class instance.
     */
    private static StatefulSigs single_instance = null;

    private StatefulSigs() {}

    /**
     * \brief Make sure that at most one instance is generated.
     * \return Singleton instance
     */
    public static synchronized StatefulSigs get_instance() {
        if (single_instance == null) {
            single_instance = new StatefulSigs();
        }
        return single_instance;
    }

    /**
     * \brief Wrapper for OQS_API int OQS_SIG_STFL_alg_count(void);
     * \return Maximum number of supported stateful signature algorithms
     */
    public static native int max_number_sigs();

    /**
     * \brief Wrapper for OQS_API int OQS_SIG_STFL_alg_is_enabled(const char *method_name);
     * Checks whether the stateful signature algorithm alg_name is enabled
     * \param alg_name Cryptographic algorithm name
     * \return True if the stateful signature algorithm is enabled, false otherwise
     */
    public static native boolean is_sig_enabled(String alg_name);

    /**
     * \brief Wrapper for OQS_API const char *OQS_SIG_STFL_alg_identifier(size_t i);
     * \param alg_id Cryptographic algorithm numerical id
     * \return stateful signature algorithm name
     */
    public static native String get_sig_name(long alg_id);

    /**
     * \brief ArrayList of supported stateful signature algorithms
     * \return ArrayList of supported stateful signature algorithms
     */
    public static ArrayList<String> get_supported_sigs() {
        ArrayList<String> supported_sigs = new ArrayList<>();
        for (int i = 0; i < max_number_sigs(); ++i) {
            supported_sigs.add(get_sig_name(i));
        }
        return supported_sigs;
    }

    /**
     * \brief ArrayList of enabled stateful signature algorithms
     * \return ArrayList of enabled stateful signature algorithms
     */
    public static ArrayList<String> get_enabled_sigs() {
        ArrayList<String> enabled_sigs = new ArrayList<>();
        for (String elem : get_supported_sigs()) {
            if (is_sig_enabled(elem)) {
                enabled_sigs.add(elem);
            }
        }
        return enabled_sigs;
    }

    /**
     * \brief Checks whether the stateful signature algorithm \a alg_name is supported
     * \param alg_name Cryptographic algorithm name
     * \return True if the stateful signature algorithm is supported, false otherwise
     */
    public static boolean is_sig_supported(String alg_name) {
        return get_supported_sigs().contains(alg_name);
    }

}
