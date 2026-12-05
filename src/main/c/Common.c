#include <oqs/oqs.h>
#include "Common.h"

/*
 * Class:     org_openquantumsafe_Common
 * Method:    oqs_init
 * Signature: ()V
 */
JNIEXPORT void JNICALL Java_org_openquantumsafe_Common_oqs_1init
  (JNIEnv *env, jclass cls)
{
    OQS_init();
}

/*
 * Class:     org_openquantumsafe_Common
 * Method:    oqs_version
 * Signature: ()Ljava/lang/String;
 */
JNIEXPORT jstring JNICALL Java_org_openquantumsafe_Common_oqs_1version
  (JNIEnv *env, jclass cls)
{
    return (*env)->NewStringUTF(env, OQS_version());
}
