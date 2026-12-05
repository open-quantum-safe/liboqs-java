#include <oqs/oqs.h>
#include "StatefulSignature.h"
#include "handle.h"

/*
 * Class:     org_openquantumsafe_StatefulSignature
 * Method:    create_sig_stfl_new
 * Signature: (Ljava/lang/String;)V
 */
JNIEXPORT void JNICALL Java_org_openquantumsafe_StatefulSignature_create_1sig_1stfl_1new
  (JNIEnv *env, jobject obj, jstring jstr)
{
    if (jstr == NULL) return;

    // Create a liboqs::OQS_SIG_STFL pointer
    const char *str_native = (*env)->GetStringUTFChars(env, jstr, 0);
    OQS_SIG_STFL *sig = OQS_SIG_STFL_new(str_native);
    (*env)->ReleaseStringUTFChars(env, jstr, str_native);
    // Stow the native OQS_SIG_STFL pointer in the Java handle.
    setHandle(env, obj, sig, "native_sig_stfl_handle_");
}

/*
 * Class:     org_openquantumsafe_StatefulSignature
 * Method:    free_sig_stfl
 * Signature: ()V
 */
JNIEXPORT void JNICALL Java_org_openquantumsafe_StatefulSignature_free_1sig_1stfl
  (JNIEnv *env, jobject obj)
{
    OQS_SIG_STFL *sig = (OQS_SIG_STFL *) getHandle(env, obj, "native_sig_stfl_handle_");
    if (sig == NULL) return;
    OQS_SIG_STFL_free(sig);
    // Clear the handle so that the freed object cannot be used again
    setHandle(env, obj, NULL, "native_sig_stfl_handle_");
}

/*
 * Class:     org_openquantumsafe_StatefulSignature
 * Method:    get_sig_stfl_details
 * Signature: ()Lorg/openquantumsafe/StatefulSignature/StatefulSignatureDetails;
 */
JNIEXPORT jobject JNICALL Java_org_openquantumsafe_StatefulSignature_get_1sig_1stfl_1details
  (JNIEnv *env, jobject obj)
{
    OQS_SIG_STFL *sig = (OQS_SIG_STFL *) getHandle(env, obj, "native_sig_stfl_handle_");
    if (sig == NULL) return NULL;

    jclass cls = (*env)->FindClass(env, "org/openquantumsafe/StatefulSignature$StatefulSignatureDetails");
    if (cls == NULL) { fprintf(stderr, "\nCould not find class\n"); return NULL; }

    // Get the Method ID of the constructor
    jmethodID constructor_meth_id_ = (*env)->GetMethodID(env, cls, "<init>", "(Lorg/openquantumsafe/StatefulSignature;)V");
    if (NULL == constructor_meth_id_) { fprintf(stderr, "\nCould not initialize class\n"); return NULL; }

    // Call back constructor to allocate a new instance
    jobject details = (*env)->NewObject(env, cls, constructor_meth_id_, obj);

    // Copy fields from C struct to Java class
    // String method_name;
    jfieldID _method_name = (*env)->GetFieldID(env, cls, "method_name", "Ljava/lang/String;");
    (*env)->SetObjectField(env, details, _method_name, (*env)->NewStringUTF(env, sig->method_name));

    // String alg_version;
    jfieldID _alg_version = (*env)->GetFieldID(env, cls, "alg_version", "Ljava/lang/String;");
    (*env)->SetObjectField(env, details, _alg_version, (*env)->NewStringUTF(env, sig->alg_version));

    // boolean is_euf_cma;
    jfieldID _is_euf_cma = (*env)->GetFieldID(env, cls, "is_euf_cma", "Z");
    (*env)->SetBooleanField(env, details, _is_euf_cma, (jboolean) sig->euf_cma);

    // boolean is_suf_cma;
    jfieldID _is_suf_cma = (*env)->GetFieldID(env, cls, "is_suf_cma", "Z");
    (*env)->SetBooleanField(env, details, _is_suf_cma, (jboolean) sig->suf_cma);

    // long length_public_key;
    jfieldID _length_public_key = (*env)->GetFieldID(env, cls, "length_public_key", "J");
    (*env)->SetLongField(env, details, _length_public_key, (jlong) sig->length_public_key);

    // long max_length_signature;
    jfieldID _max_length_signature = (*env)->GetFieldID(env, cls, "max_length_signature", "J");
    (*env)->SetLongField(env, details, _max_length_signature, (jlong) sig->length_signature);

    return details;
}

/*
 * Class:     org_openquantumsafe_StatefulSignature
 * Method:    verify
 * Signature: ([BJ[BJ[B)Z
 */
JNIEXPORT jboolean JNICALL Java_org_openquantumsafe_StatefulSignature_verify
  (JNIEnv *env, jobject obj, jbyteArray jmessage, jlong message_len,
      jbyteArray jsignature, jlong signature_len, jbyteArray jpublic_key)
{
    OQS_SIG_STFL *sig = (OQS_SIG_STFL *) getHandle(env, obj, "native_sig_stfl_handle_");

    // liboqs reads message_len bytes from the message, signature_len bytes from
    // the signature and length_public_key bytes from the public key, so refuse
    // lengths longer than the arrays
    if (sig == NULL || jmessage == NULL || jsignature == NULL || jpublic_key == NULL ||
        message_len < 0 || message_len > (*env)->GetArrayLength(env, jmessage) ||
        signature_len < 0 || signature_len > (*env)->GetArrayLength(env, jsignature) ||
        (size_t) (*env)->GetArrayLength(env, jpublic_key) < sig->length_public_key) {
        return JNI_FALSE;
    }

    jbyte *message_native = (*env)->GetByteArrayElements(env, jmessage, 0);
    jbyte *signature_native = (*env)->GetByteArrayElements(env, jsignature, 0);
    jbyte *public_key_native = (*env)->GetByteArrayElements(env, jpublic_key, 0);

    OQS_STATUS rv_ = OQS_SIG_STFL_verify(sig, (uint8_t*) message_native, (size_t) message_len,
                                         (uint8_t*) signature_native, (size_t) signature_len,
                                         (uint8_t*) public_key_native);

    // Release C memory
    (*env)->ReleaseByteArrayElements(env, jmessage, message_native, JNI_ABORT);
    (*env)->ReleaseByteArrayElements(env, jsignature, signature_native, JNI_ABORT);
    (*env)->ReleaseByteArrayElements(env, jpublic_key, public_key_native, JNI_ABORT);

    return (rv_ == OQS_SUCCESS) ? JNI_TRUE : JNI_FALSE;
}
