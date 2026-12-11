#include <oqs/oqs.h>
#include "StatefulSigs.h"

/*
 * Class:     org_openquantumsafe_StatefulSigs
 * Method:    max_number_sigs
 * Signature: ()I
 */
JNIEXPORT jint JNICALL Java_org_openquantumsafe_StatefulSigs_max_1number_1sigs
  (JNIEnv *env, jclass cls)
{
    return (jint) OQS_SIG_STFL_alg_count();
}

/*
 * Class:     org_openquantumsafe_StatefulSigs
 * Method:    is_sig_enabled
 * Signature: (Ljava/lang/String;)Z
 */
JNIEXPORT jboolean JNICALL Java_org_openquantumsafe_StatefulSigs_is_1sig_1enabled
  (JNIEnv *env, jclass cls, jstring jstr)
{
    if (jstr == NULL) return JNI_FALSE;
    const char *str_native = (*env)->GetStringUTFChars(env, jstr, 0);
    int is_enabled = OQS_SIG_STFL_alg_is_enabled(str_native);
    (*env)->ReleaseStringUTFChars(env, jstr, str_native);
    return (is_enabled) ? JNI_TRUE : JNI_FALSE;
}

/*
 * Class:     org_openquantumsafe_StatefulSigs
 * Method:    get_sig_name
 * Signature: (J)Ljava/lang/String;
 */
JNIEXPORT jstring JNICALL Java_org_openquantumsafe_StatefulSigs_get_1sig_1name
  (JNIEnv *env, jclass cls, jlong alg_id)
{
    const char *str_native = OQS_SIG_STFL_alg_identifier((size_t) alg_id);
    if (str_native == NULL) return NULL;
    return (*env)->NewStringUTF(env, str_native);
}
