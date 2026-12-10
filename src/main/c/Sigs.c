#include <oqs/oqs.h>
#include "Sigs.h"

/*
 * Class:     org_openquantumsafe_Sigs
 * Method:    max_number_sigs
 * Signature: ()I
 */
JNIEXPORT jint JNICALL Java_org_openquantumsafe_Sigs_max_1number_1sigs
  (JNIEnv *env, jclass cls)
{
    return (jint) OQS_SIG_alg_count();
}

/*
 * Class:     org_openquantumsafe_Sigs
 * Method:    is_sig_enabled
 * Signature: (Ljava/lang/String;)Z
 */
JNIEXPORT jboolean JNICALL Java_org_openquantumsafe_Sigs_is_1sig_1enabled
  (JNIEnv *env, jclass cls, jstring jstr)
{
    if (jstr == NULL) return JNI_FALSE;
    const char *str_native = (*env)->GetStringUTFChars(env, jstr, 0);
    int is_enabled = OQS_SIG_alg_is_enabled (str_native);
	(*env)->ReleaseStringUTFChars(env, jstr, str_native);
    return (is_enabled) ? JNI_TRUE : JNI_FALSE;
}

/*
 * Class:     org_openquantumsafe_Sigs
 * Method:    get_sig_name
 * Signature: (J)Ljava/lang/String;
 */
JNIEXPORT jstring JNICALL Java_org_openquantumsafe_Sigs_get_1sig_1name
  (JNIEnv *env, jclass cls, jlong alg_id)
{
    const char *str_native = OQS_SIG_alg_identifier((size_t) alg_id);
    return (*env)->NewStringUTF(env, str_native);
}

/*
 * Class:     org_openquantumsafe_Sigs
 * Method:    supports_ctx_str
 * Signature: (Ljava/lang/String;)Z
 */
JNIEXPORT jboolean JNICALL Java_org_openquantumsafe_Sigs_supports_1ctx_1str
  (JNIEnv *env, jclass cls, jstring jstr)
{
    if (jstr == NULL) return JNI_FALSE;
    const char *str_native = (*env)->GetStringUTFChars(env, jstr, 0);
    bool supported = OQS_SIG_supports_ctx_str(str_native);
    (*env)->ReleaseStringUTFChars(env, jstr, str_native);
    return (supported) ? JNI_TRUE : JNI_FALSE;
}
