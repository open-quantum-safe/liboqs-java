[![GitHub Actions Build Status](https://github.com/open-quantum-safe/liboqs-java/actions/workflows/java.yml/badge.svg)](https://github.com/open-quantum-safe/liboqs-java/actions/workflows/java.yml)

# liboqs-java: Java wrapper for liboqs

**liboqs-java** offers a Java wrapper providing quantum-resistant cryptographic algorithms via [liboqs](https://github.com/open-quantum-safe/liboqs/).


## Overview

The **Open Quantum Safe (OQS) project** has the goal of developing and prototyping quantum-resistant cryptography.

**liboqs** is an open source C library for quantum-resistant cryptographic algorithms. See more about liboqs at https://github.com/open-quantum-safe/liboqs, including a list of supported algorithms.

**liboqs-java** is an open source Java wrapper for the liboqs C library that provides:
* a common API for post-quantum key encapsulation mechanisms and digital signature schemes
* a collection of open source implementations of post-quantum cryptography algorithms

The OQS project also provides prototype integrations into application-level protocols to enable testing of quantum-resistant cryptography.

More information on OQS can be found on https://openquantumsafe.org.



## liboqs-java

This solution implements a Java wrapper for the C OQS library. It contains the following directories:

* __`src/main/c/`:__ Native C JNI wrapper code that interfaces with liboqs.

* __`src/main/java/org/openquantumsafe/`:__  Java wrappers for the liboqs C library.

* __`src/test/java/org/openquantumsafe/`:__  Unit tests.

* __`examples/`:__  Key encapsulation, digital signatures and rand examples.


`liboqs-java` defines four main classes: **`KeyEncapsulation`** and **`Signature`**, providing post-quantum key encapsulation and signature mechanisms, respectively, and **`KEMs`** and **`Sigs`**, containing only static member functions that provide information related to the available key encapsulation mechanisms or signature mechanism, respectively.

`KeyEncapsulation` and/or `Signature` must be instantiated with a string identifying one of mechanisms supported by liboqs; these can be enumerated using the `KEMs.get_enabled_KEMs()` and `Sigs.get_enabled_sigs()` methods.

For ML-KEM, `KeyEncapsulation` also supports derandomized key generation and encapsulation, which take a seed in place of fresh randomness: `generate_keypair(seed)` and `encap_secret(public_key, seed)`, with seed lengths given by `get_keypair_seed_length()` and `get_encaps_seed_length()`. Signature algorithms that accept a context string (ML-DSA and SLH-DSA) report it through `Signature.supports_ctx_str()` or `Sigs.supports_ctx_str(alg_name)`.

**`StatefulSignature`** and **`StatefulSigs`** provide verification of stateful hash-based signatures (XMSS, XMSS^MT and LMS/HSS); see [Stateful signatures](#stateful-signatures) below.

Support for alternative RNGs is provided via the `randombytes` functions. `Common.oqs_version()` returns the version of the liboqs library that liboqs-java is linked against.

The examples in the [examples](./examples/) directory are self-explanatory and provide more details about the wrapper's API.



## Limitations and security
`liboqs` and `liboqs-java` are designed for prototyping and evaluating quantum-resistant cryptography. Security of proposed quantum-resistant algorithms may rapidly change as research advances, and may ultimately be completely insecure against either classical or quantum computers.

We believe that the NIST Post-Quantum Cryptography standardization project is currently the best avenue to identifying potentially quantum-resistant algorithms. `liboqs` does not intend to "pick winners", and we strongly recommend that applications and protocols rely on the outcomes of the NIST standardization project when deploying post-quantum cryptography.

We acknowledge that some parties may want to begin deploying post-quantum cryptography prior to the conclusion of the NIST standardization project. We strongly recommend that any attempts to do make use of so-called hybrid cryptography, in which post-quantum public-key algorithms are used alongside traditional public key algorithms (like RSA or elliptic curves) so that the solution is at least no less secure than existing traditional cryptography.

`liboqs-java` is provided "as is", without warranty of any kind. See [LICENSE](./LICENSE) for the full disclaimer.



## Building
Builds are tested in GitHub Actions on Linux (Ubuntu), macOS ([macos-latest runner](https://docs.github.com/en/actions/using-github-hosted-runners/using-github-hosted-runners/about-github-hosted-runners#standard-github-hosted-runners-for-public-repositories)) and Windows (MinGW-w64 GCC with Java 8).

`liboqs-java` 0.4.0 requires `liboqs` 0.17.0 or later. The `master` branch of `liboqs-java` is tested against the `main` branch of `liboqs`.

### Pre-requisites
To build the Java OQS wrapper you need a Java Development Kit (JDK), such as [OpenJDK](https://openjdk.java.net/) >= 8 and [Apache Maven](https://maven.apache.org/).

To build `liboqs-java` first download or clone this java wrapper into a `liboqs-java` folder, e.g.,

```
git clone -b master https://github.com/open-quantum-safe/liboqs-java.git
```

### Windows Build

#### Prerequisites

- MinGW-w64 GCC (version 11.5.0 or later)
- CMake
- JDK 1.8
- Maven 3.8.8
- Git

#### Installation Steps

1. Install MinGW-w64 GCC:
- Download from [WinLibs](https://winlibs.com/#download-release)
- Extract the ZIP file to a directory without spaces
- Add the bin directory to PATH environment variable (e.g., `E:\develop\mingw64\bin`)
  - Via Control Panel → System → System Info → Advanced System Settings → Advanced → Environment Variables → PATH
  - Or via command line: `setx PATH "E:\develop\mingw64\bin;%PATH%"` (not recommended)

2. Install CMake:
- Either via winget: `winget install cmake`
- Or download from [cmake.org](https://cmake.org/download/)
- Ensure CMake is added to PATH

3. Verify installations (by open cmd and type):
```bash
gcc --version
cmake --version
```

4. Build liboqs:
```bash
git clone --branch 0.17.0 https://github.com/open-quantum-safe/liboqs/
cd liboqs
cmake -G "MinGW Makefiles" -DCMAKE_C_COMPILER=gcc -DBUILD_SHARED_LIBS=OFF -S . -B build
cmake --build build -j4
cd ..
```

5. Install Java dependencies:
- Install JDK 1.8 from [OpenLogic](https://www.openlogic.com/openjdk-downloads)
- Install Maven 3.8.8 from [Maven](https://maven.apache.org/)
- Add both to PATH environment variables
- Verify Java installations:
```bash
java -version
mvn -version
```

If you clone the liboqs under `liboqs-java` directory, then you can run the following command to build the package:
```bash
mvn package -P windows
```

Or else, you should run
```bash
mvn package -P windows -Dliboqs.include.dir="<path-to-save-liboqs>\liboqs\build\include" -Dliboqs.lib.dir="<path-to-save-liboqs>\liboqs\build\lib"
```

### Linux/MacOS

#### Prerequisites
- JDK 1.8
- GCC
- CMake
- ninja-build
- Maven
- OpenSSL 3.0 or newer (required by `liboqs` 0.17.0 and later)

#### Build Instructions

First, you must build [liboqs](https://github.com/open-quantum-safe/liboqs/) 0.17.0 or later according to the liboqs building instructions with static library, followed (optionally) by a `sudo cmake --install build` to ensure that the compiled library is visible system-wide (by default it installs under `/usr/local/include` and `/usr/local/lib` on Linux/macOS).

1. Build the liboqs C library to generate liboqs.a
```bash
cd <path-to-save-liboqs>
git clone --branch 0.17.0 https://github.com/open-quantum-safe/liboqs/
cd liboqs
cmake -S . -B build
cmake --build build -j4
#optional 
sudo cmake --install build
cd ..
```

This step will generate the `liboqs/build/liboqs.a` file. 

### Building the Java OQS wrapper

To build the `liboqs-java` wrapper type for different operating systems add the `-P <OS>` flag, where `<OS> = {linux, macosx, windows}`.

For instance, to build `liboqs-java` for MacOS, type:
```
mvn package -P macosx -Dliboqs.include.dir="/usr/local/include" -Dliboqs.lib.dir="/usr/local/lib"
```
The above command will compile the C and Java files and also run the unit tests.

If you don't want to install the `liboqs` library system-wide, you **have to** change `<liboqs.include.dir>` to `<path-to-save-liboqs>/liboqs/build/include` and `<liboqs.lib.dir>` to `<path-to-save-liboqs>/liboqs/build/lib`:
```
mvn package -P macosx -Dliboqs.include.dir="<path-to-save-liboqs>/liboqs/build/include" -Dliboqs.lib.dir="<path-to-save-liboqs>/liboqs/build/lib"
```

To build without running the default unit tests you can use the `-Dmaven.test.skip=true` command line option as follows:
```
mvn package -P macosx -Dliboqs.include.dir="/usr/local/include" -Dliboqs.lib.dir="/usr/local/lib" -Dmaven.test.skip=true
```

The default profile for building is `linux`, so when building on Linux the `-P <OS>` command line option may be omitted.

You may also omit the `-Dliboqs.include.dir` and `-Dliboqs.lib.dir` options in case you installed liboqs in `/usr/local` (true if you ran `sudo cmake --install build` after building liboqs).

Both the above commands will create a `target` directory with the build files, as well as a `src/main/resources` directory that will contain the `liboqs-jni.so` native library. Finally, a `liboqs-java.jar` will be created inside the `target` directory that will contain all the class files as well as the `liboqs-jni.so` native library.

### Stateful signatures

`liboqs` disables the stateful signature algorithms (XMSS, XMSS^MT and LMS/HSS) by default. To verify stateful signatures with `liboqs-java`, build `liboqs` with them enabled, for example:
```bash
cmake -S . -B build -DOQS_ENABLE_SIG_STFL_XMSS=ON -DOQS_ENABLE_SIG_STFL_LMS=ON
```
`liboqs-java` wraps only stateful signature *verification*, through the `StatefulSignature` class:
```java
StatefulSignature verifier = new StatefulSignature("XMSS-SHA2_10_256");
boolean is_valid = verifier.verify(message, signature, public_key);
```
Stateful key generation and signing are not wrapped: a stateful secret key must never sign twice from the same state, which requires careful management of the key's state outside `liboqs-java`. The tests for stateful signature verification are skipped if `liboqs` was built without these algorithms.

### Building and running the examples

The examples include:

1. **Key Encapsulation example:**

    ![alt text][KEM-overview]

1. **Digital Signatures example:**

    ![alt text][DS-overview]

1. **Rand example:**
    Print random bytes from
    * OpenSSL
    * System (default)

#### 1) Key Encapsulation example

To compile and run the KEM example, type:

##### Windows

```
$ javac -cp target/liboqs-java.jar examples\KEMExample.java
$ java -cp "target\liboqs-java.jar;examples\" KEMExample
```

##### Linux/MacOS

```
javac -cp target/liboqs-java.jar examples/KEMExample.java
java -cp target/liboqs-java.jar:examples/ KEMExample
```

```
Supported KEMs:
BIKE-L1 BIKE-L3 BIKE-L5 Classic-McEliece-348864 Classic-McEliece-348864f Classic-McEliece-460896 Classic-McEliece-460896f Classic-McEliece-6688128 Classic-McEliece-6688128f Classic-McEliece-6960119 Classic-McEliece-6960119f Classic-McEliece-8192128 Classic-McEliece-8192128f HQC-1 HQC-3 HQC-5 Kyber512 Kyber768 Kyber1024 ML-KEM-512 ML-KEM-768 ML-KEM-1024 NTRU-HPS-2048-509 NTRU-HPS-2048-677 NTRU-HPS-4096-821 NTRU-HPS-4096-1229 NTRU-HRSS-701 NTRU-HRSS-1373 sntrup761 FrodoKEM-640-AES FrodoKEM-640-SHAKE FrodoKEM-976-AES FrodoKEM-976-SHAKE FrodoKEM-1344-AES FrodoKEM-1344-SHAKE eFrodoKEM-640-AES eFrodoKEM-640-SHAKE eFrodoKEM-976-AES eFrodoKEM-976-SHAKE eFrodoKEM-1344-AES eFrodoKEM-1344-SHAKE 

Enabled KEMs:
BIKE-L1 BIKE-L3 BIKE-L5 HQC-1 HQC-3 HQC-5 Kyber512 Kyber768 Kyber1024 ML-KEM-512 ML-KEM-768 ML-KEM-1024 NTRU-HPS-2048-509 NTRU-HPS-2048-677 NTRU-HPS-4096-821 NTRU-HPS-4096-1229 NTRU-HRSS-701 NTRU-HRSS-1373 sntrup761 FrodoKEM-640-AES FrodoKEM-640-SHAKE FrodoKEM-976-AES FrodoKEM-976-SHAKE FrodoKEM-1344-AES FrodoKEM-1344-SHAKE eFrodoKEM-640-AES eFrodoKEM-640-SHAKE eFrodoKEM-976-AES eFrodoKEM-976-SHAKE eFrodoKEM-1344-AES eFrodoKEM-1344-SHAKE 

KEM Details:
  Name: ML-KEM-512
  Version: FIPS203
  Claimed NIST level: 1
  Is IND-CCA: true
  Length public key (bytes): 800
  Length secret key (bytes): 1632
  Length ciphertext (bytes): 768
  Length shared secret (bytes): 32
  Length keypair seed (bytes): 64
  Length encaps seed (bytes): 32

Client public key:
16 05 5A CC 04 5C 9B 14 ... 69 C0 3B 48 C4 9B 91 F1 

It took 2 millisecs to generate the key pair.
It took 0 millisecs to encapsulate the secret.
It took 0 millisecs to decapsulate the secret.

Secret key (Base64):
FgikNIedL6SyuMeLDZIchoGGrSPBKLtjfnCEVAFeiBK4XBfA9MZbHXgBUrg3CBGn ...

Shared secrets coincide? true

Shared secrets (Base64):
pt290VJCD3uo/zXtlXuJkESfDx6zfduSV7fid+sBG9Q=

Public key (Base64):
FgVazARcmxSy1osuiIuEUxVH4aSwdiFYgvEgEYpZWsqmm+c/f8tBe4BOTKpXUet3 ...

Ciphertext (Base64):
H51gMa95xwuZkW1kZ+VXVU1z4uR+ff76T3YKwvV7yQ1P1YJy1XjCKj0DV4sjcRtR ...

Client shared secret:
A6 DD BD D1 52 42 0F 7B ... 57 B7 E2 77 EB 01 1B D4 

Server shared secret:
A6 DD BD D1 52 42 0F 7B ... 57 B7 E2 77 EB 01 1B D4 

Shared secrets coincide? true
```

#### 2) Signatures example

##### Windows

```
$ javac -cp target/liboqs-java.jar examples/SigExample.java
$ java -cp "target/liboqs-java.jar;examples\" SigExample
```

##### Linux/MacOS

```
javac -cp target/liboqs-java.jar examples/SigExample.java
java -cp target/liboqs-java.jar:examples/ SigExample
```

```
Supported signatures:
ML-DSA-44 ML-DSA-65 ML-DSA-87 ML-DSA-44-extmu ML-DSA-65-extmu ML-DSA-87-extmu Falcon-512 Falcon-1024 Falcon-padded-512 Falcon-padded-1024 MAYO-1 MAYO-2 MAYO-3 MAYO-5 cross-rsdp-128-balanced cross-rsdp-128-fast cross-rsdp-128-small cross-rsdp-192-balanced cross-rsdp-192-fast cross-rsdp-192-small cross-rsdp-256-balanced cross-rsdp-256-fast cross-rsdp-256-small cross-rsdpg-128-balanced cross-rsdpg-128-fast cross-rsdpg-128-small cross-rsdpg-192-balanced cross-rsdpg-192-fast cross-rsdpg-192-small cross-rsdpg-256-balanced cross-rsdpg-256-fast cross-rsdpg-256-small QRUOV-1q7L10-aes QRUOV-1q7L10-shake QRUOV-1q31L3-aes QRUOV-1q31L3-shake QRUOV-1q31L10-aes QRUOV-1q31L10-shake QRUOV-1q127L3-aes QRUOV-1q127L3-shake QRUOV-1q127L10-aes QRUOV-1q127L10-shake QRUOV-3q7L10-aes QRUOV-3q7L10-shake QRUOV-3q31L3-aes QRUOV-3q31L3-shake QRUOV-3q31L10-aes QRUOV-3q31L10-shake QRUOV-3q127L3-aes QRUOV-3q127L3-shake QRUOV-3q127L10-aes QRUOV-3q127L10-shake QRUOV-5q7L10-aes QRUOV-5q7L10-shake QRUOV-5q31L3-aes QRUOV-5q31L3-shake QRUOV-5q31L10-aes QRUOV-5q31L10-shake QRUOV-5q127L3-aes QRUOV-5q127L3-shake QRUOV-5q127L10-aes QRUOV-5q127L10-shake OV-Is OV-Ip OV-III OV-V OV-Is-pkc OV-Ip-pkc OV-III-pkc OV-V-pkc OV-Is-pkc-skc OV-Ip-pkc-skc OV-III-pkc-skc OV-V-pkc-skc SNOVA_I_K SNOVA_I_K_AES SNOVA_I_B SNOVA_I_B_AES SNOVA_I_S SNOVA_I_S_AES SNOVA_III_K SNOVA_III_K_AES SNOVA_III_B SNOVA_III_B_AES SNOVA_III_S SNOVA_III_S_AES SNOVA_V_K SNOVA_V_K_AES SNOVA_V_B SNOVA_V_B_AES SNOVA_V_S SNOVA_V_S_AES mqom3_cat1_gf16_fast_ct mqom3_cat1_gf16_fast_ot mqom3_cat1_gf16_short_ct mqom3_cat1_gf16_short_ot mqom3_cat1_gf2_shorter_ct mqom3_cat1_gf2_shorter_ot mqom3_cat3_gf16_fast_ct mqom3_cat3_gf16_fast_ot mqom3_cat3_gf16_short_ct mqom3_cat3_gf16_short_ot mqom3_cat3_gf2_shorter_ct mqom3_cat3_gf2_shorter_ot mqom3_cat5_gf16_fast_ct mqom3_cat5_gf16_fast_ot mqom3_cat5_gf16_short_ct mqom3_cat5_gf16_short_ot mqom3_cat5_gf2_shorter_ct mqom3_cat5_gf2_shorter_ot SDitH3-L1-gf2-short SDitH3-L1-gf2-short-cipherpow SDitH3-L1-gf2-fast SDitH3-L1-gf2-fast-cipherpow SDitH3-L3-gf2-short SDitH3-L3-gf2-short-cipherpow SDitH3-L3-gf2-fast SDitH3-L3-gf2-fast-cipherpow SDitH3-L5-gf2-short SDitH3-L5-gf2-short-cipherpow SDitH3-L5-gf2-fast SDitH3-L5-gf2-fast-cipherpow SQIsign-p324-3 SQIsign-p500-27 SQIsign-p664-17 FAEST-128S FAEST-128F FAEST-EM-128S FAEST-EM-128F FAEST-192S FAEST-192F FAEST-EM-192S FAEST-EM-192F FAEST-256S FAEST-256F FAEST-EM-256S FAEST-EM-256F SLH_DSA_PURE_SHA2_128S SLH_DSA_PURE_SHA2_128F SLH_DSA_PURE_SHA2_192S SLH_DSA_PURE_SHA2_192F SLH_DSA_PURE_SHA2_256S SLH_DSA_PURE_SHA2_256F SLH_DSA_PURE_SHAKE_128S SLH_DSA_PURE_SHAKE_128F SLH_DSA_PURE_SHAKE_192S SLH_DSA_PURE_SHAKE_192F SLH_DSA_PURE_SHAKE_256S SLH_DSA_PURE_SHAKE_256F SLH_DSA_SHA2_224_PREHASH_SHA2_128S SLH_DSA_SHA2_224_PREHASH_SHA2_128F SLH_DSA_SHA2_224_PREHASH_SHA2_192S SLH_DSA_SHA2_224_PREHASH_SHA2_192F SLH_DSA_SHA2_224_PREHASH_SHA2_256S SLH_DSA_SHA2_224_PREHASH_SHA2_256F SLH_DSA_SHA2_224_PREHASH_SHAKE_128S SLH_DSA_SHA2_224_PREHASH_SHAKE_128F SLH_DSA_SHA2_224_PREHASH_SHAKE_192S SLH_DSA_SHA2_224_PREHASH_SHAKE_192F SLH_DSA_SHA2_224_PREHASH_SHAKE_256S SLH_DSA_SHA2_224_PREHASH_SHAKE_256F SLH_DSA_SHA2_256_PREHASH_SHA2_128S SLH_DSA_SHA2_256_PREHASH_SHA2_128F SLH_DSA_SHA2_256_PREHASH_SHA2_192S SLH_DSA_SHA2_256_PREHASH_SHA2_192F SLH_DSA_SHA2_256_PREHASH_SHA2_256S SLH_DSA_SHA2_256_PREHASH_SHA2_256F SLH_DSA_SHA2_256_PREHASH_SHAKE_128S SLH_DSA_SHA2_256_PREHASH_SHAKE_128F SLH_DSA_SHA2_256_PREHASH_SHAKE_192S SLH_DSA_SHA2_256_PREHASH_SHAKE_192F SLH_DSA_SHA2_256_PREHASH_SHAKE_256S SLH_DSA_SHA2_256_PREHASH_SHAKE_256F SLH_DSA_SHA2_384_PREHASH_SHA2_128S SLH_DSA_SHA2_384_PREHASH_SHA2_128F SLH_DSA_SHA2_384_PREHASH_SHA2_192S SLH_DSA_SHA2_384_PREHASH_SHA2_192F SLH_DSA_SHA2_384_PREHASH_SHA2_256S SLH_DSA_SHA2_384_PREHASH_SHA2_256F SLH_DSA_SHA2_384_PREHASH_SHAKE_128S SLH_DSA_SHA2_384_PREHASH_SHAKE_128F SLH_DSA_SHA2_384_PREHASH_SHAKE_192S SLH_DSA_SHA2_384_PREHASH_SHAKE_192F SLH_DSA_SHA2_384_PREHASH_SHAKE_256S SLH_DSA_SHA2_384_PREHASH_SHAKE_256F SLH_DSA_SHA2_512_PREHASH_SHA2_128S SLH_DSA_SHA2_512_PREHASH_SHA2_128F SLH_DSA_SHA2_512_PREHASH_SHA2_192S SLH_DSA_SHA2_512_PREHASH_SHA2_192F SLH_DSA_SHA2_512_PREHASH_SHA2_256S SLH_DSA_SHA2_512_PREHASH_SHA2_256F SLH_DSA_SHA2_512_PREHASH_SHAKE_128S SLH_DSA_SHA2_512_PREHASH_SHAKE_128F SLH_DSA_SHA2_512_PREHASH_SHAKE_192S SLH_DSA_SHA2_512_PREHASH_SHAKE_192F SLH_DSA_SHA2_512_PREHASH_SHAKE_256S SLH_DSA_SHA2_512_PREHASH_SHAKE_256F SLH_DSA_SHA2_512_224_PREHASH_SHA2_128S SLH_DSA_SHA2_512_224_PREHASH_SHA2_128F SLH_DSA_SHA2_512_224_PREHASH_SHA2_192S SLH_DSA_SHA2_512_224_PREHASH_SHA2_192F SLH_DSA_SHA2_512_224_PREHASH_SHA2_256S SLH_DSA_SHA2_512_224_PREHASH_SHA2_256F SLH_DSA_SHA2_512_224_PREHASH_SHAKE_128S SLH_DSA_SHA2_512_224_PREHASH_SHAKE_128F SLH_DSA_SHA2_512_224_PREHASH_SHAKE_192S SLH_DSA_SHA2_512_224_PREHASH_SHAKE_192F SLH_DSA_SHA2_512_224_PREHASH_SHAKE_256S SLH_DSA_SHA2_512_224_PREHASH_SHAKE_256F SLH_DSA_SHA2_512_256_PREHASH_SHA2_128S SLH_DSA_SHA2_512_256_PREHASH_SHA2_128F SLH_DSA_SHA2_512_256_PREHASH_SHA2_192S SLH_DSA_SHA2_512_256_PREHASH_SHA2_192F SLH_DSA_SHA2_512_256_PREHASH_SHA2_256S SLH_DSA_SHA2_512_256_PREHASH_SHA2_256F SLH_DSA_SHA2_512_256_PREHASH_SHAKE_128S SLH_DSA_SHA2_512_256_PREHASH_SHAKE_128F SLH_DSA_SHA2_512_256_PREHASH_SHAKE_192S SLH_DSA_SHA2_512_256_PREHASH_SHAKE_192F SLH_DSA_SHA2_512_256_PREHASH_SHAKE_256S SLH_DSA_SHA2_512_256_PREHASH_SHAKE_256F SLH_DSA_SHA3_224_PREHASH_SHA2_128S SLH_DSA_SHA3_224_PREHASH_SHA2_128F SLH_DSA_SHA3_224_PREHASH_SHA2_192S SLH_DSA_SHA3_224_PREHASH_SHA2_192F SLH_DSA_SHA3_224_PREHASH_SHA2_256S SLH_DSA_SHA3_224_PREHASH_SHA2_256F SLH_DSA_SHA3_224_PREHASH_SHAKE_128S SLH_DSA_SHA3_224_PREHASH_SHAKE_128F SLH_DSA_SHA3_224_PREHASH_SHAKE_192S SLH_DSA_SHA3_224_PREHASH_SHAKE_192F SLH_DSA_SHA3_224_PREHASH_SHAKE_256S SLH_DSA_SHA3_224_PREHASH_SHAKE_256F SLH_DSA_SHA3_256_PREHASH_SHA2_128S SLH_DSA_SHA3_256_PREHASH_SHA2_128F SLH_DSA_SHA3_256_PREHASH_SHA2_192S SLH_DSA_SHA3_256_PREHASH_SHA2_192F SLH_DSA_SHA3_256_PREHASH_SHA2_256S SLH_DSA_SHA3_256_PREHASH_SHA2_256F SLH_DSA_SHA3_256_PREHASH_SHAKE_128S SLH_DSA_SHA3_256_PREHASH_SHAKE_128F SLH_DSA_SHA3_256_PREHASH_SHAKE_192S SLH_DSA_SHA3_256_PREHASH_SHAKE_192F SLH_DSA_SHA3_256_PREHASH_SHAKE_256S SLH_DSA_SHA3_256_PREHASH_SHAKE_256F SLH_DSA_SHA3_384_PREHASH_SHA2_128S SLH_DSA_SHA3_384_PREHASH_SHA2_128F SLH_DSA_SHA3_384_PREHASH_SHA2_192S SLH_DSA_SHA3_384_PREHASH_SHA2_192F SLH_DSA_SHA3_384_PREHASH_SHA2_256S SLH_DSA_SHA3_384_PREHASH_SHA2_256F SLH_DSA_SHA3_384_PREHASH_SHAKE_128S SLH_DSA_SHA3_384_PREHASH_SHAKE_128F SLH_DSA_SHA3_384_PREHASH_SHAKE_192S SLH_DSA_SHA3_384_PREHASH_SHAKE_192F SLH_DSA_SHA3_384_PREHASH_SHAKE_256S SLH_DSA_SHA3_384_PREHASH_SHAKE_256F SLH_DSA_SHA3_512_PREHASH_SHA2_128S SLH_DSA_SHA3_512_PREHASH_SHA2_128F SLH_DSA_SHA3_512_PREHASH_SHA2_192S SLH_DSA_SHA3_512_PREHASH_SHA2_192F SLH_DSA_SHA3_512_PREHASH_SHA2_256S SLH_DSA_SHA3_512_PREHASH_SHA2_256F SLH_DSA_SHA3_512_PREHASH_SHAKE_128S SLH_DSA_SHA3_512_PREHASH_SHAKE_128F SLH_DSA_SHA3_512_PREHASH_SHAKE_192S SLH_DSA_SHA3_512_PREHASH_SHAKE_192F SLH_DSA_SHA3_512_PREHASH_SHAKE_256S SLH_DSA_SHA3_512_PREHASH_SHAKE_256F SLH_DSA_SHAKE_128_PREHASH_SHA2_128S SLH_DSA_SHAKE_128_PREHASH_SHA2_128F SLH_DSA_SHAKE_128_PREHASH_SHA2_192S SLH_DSA_SHAKE_128_PREHASH_SHA2_192F SLH_DSA_SHAKE_128_PREHASH_SHA2_256S SLH_DSA_SHAKE_128_PREHASH_SHA2_256F SLH_DSA_SHAKE_128_PREHASH_SHAKE_128S SLH_DSA_SHAKE_128_PREHASH_SHAKE_128F SLH_DSA_SHAKE_128_PREHASH_SHAKE_192S SLH_DSA_SHAKE_128_PREHASH_SHAKE_192F SLH_DSA_SHAKE_128_PREHASH_SHAKE_256S SLH_DSA_SHAKE_128_PREHASH_SHAKE_256F SLH_DSA_SHAKE_256_PREHASH_SHA2_128S SLH_DSA_SHAKE_256_PREHASH_SHA2_128F SLH_DSA_SHAKE_256_PREHASH_SHA2_192S SLH_DSA_SHAKE_256_PREHASH_SHA2_192F SLH_DSA_SHAKE_256_PREHASH_SHA2_256S SLH_DSA_SHAKE_256_PREHASH_SHA2_256F SLH_DSA_SHAKE_256_PREHASH_SHAKE_128S SLH_DSA_SHAKE_256_PREHASH_SHAKE_128F SLH_DSA_SHAKE_256_PREHASH_SHAKE_192S SLH_DSA_SHAKE_256_PREHASH_SHAKE_192F SLH_DSA_SHAKE_256_PREHASH_SHAKE_256S SLH_DSA_SHAKE_256_PREHASH_SHAKE_256F 

Enabled signatures:
ML-DSA-44 ML-DSA-65 ML-DSA-87 ML-DSA-44-extmu ML-DSA-65-extmu ML-DSA-87-extmu Falcon-512 Falcon-1024 Falcon-padded-512 Falcon-padded-1024 MAYO-1 MAYO-2 MAYO-3 MAYO-5 cross-rsdp-128-balanced cross-rsdp-128-fast cross-rsdp-128-small cross-rsdp-192-balanced cross-rsdp-192-fast cross-rsdp-192-small cross-rsdp-256-balanced cross-rsdp-256-fast cross-rsdp-256-small cross-rsdpg-128-balanced cross-rsdpg-128-fast cross-rsdpg-128-small cross-rsdpg-192-balanced cross-rsdpg-192-fast cross-rsdpg-192-small cross-rsdpg-256-balanced cross-rsdpg-256-fast cross-rsdpg-256-small QRUOV-1q7L10-aes QRUOV-1q7L10-shake QRUOV-1q31L3-aes QRUOV-1q31L3-shake QRUOV-1q31L10-aes QRUOV-1q31L10-shake QRUOV-1q127L3-aes QRUOV-1q127L3-shake QRUOV-1q127L10-aes QRUOV-1q127L10-shake QRUOV-3q7L10-aes QRUOV-3q7L10-shake QRUOV-3q31L3-aes QRUOV-3q31L3-shake QRUOV-3q31L10-aes QRUOV-3q31L10-shake QRUOV-3q127L3-aes QRUOV-3q127L3-shake QRUOV-3q127L10-aes QRUOV-3q127L10-shake QRUOV-5q7L10-aes QRUOV-5q7L10-shake QRUOV-5q31L3-aes QRUOV-5q31L3-shake QRUOV-5q31L10-aes QRUOV-5q31L10-shake QRUOV-5q127L3-aes QRUOV-5q127L3-shake QRUOV-5q127L10-aes QRUOV-5q127L10-shake OV-Is OV-Ip OV-III OV-V OV-Is-pkc OV-Ip-pkc OV-III-pkc OV-V-pkc OV-Is-pkc-skc OV-Ip-pkc-skc OV-III-pkc-skc OV-V-pkc-skc SNOVA_I_K SNOVA_I_K_AES SNOVA_I_B SNOVA_I_B_AES SNOVA_I_S SNOVA_I_S_AES SNOVA_III_K SNOVA_III_K_AES SNOVA_III_B SNOVA_III_B_AES SNOVA_III_S SNOVA_III_S_AES SNOVA_V_K SNOVA_V_K_AES SNOVA_V_B SNOVA_V_B_AES SNOVA_V_S SNOVA_V_S_AES mqom3_cat1_gf16_fast_ct mqom3_cat1_gf16_fast_ot mqom3_cat1_gf16_short_ct mqom3_cat1_gf16_short_ot mqom3_cat1_gf2_shorter_ct mqom3_cat1_gf2_shorter_ot mqom3_cat3_gf16_fast_ct mqom3_cat3_gf16_fast_ot mqom3_cat3_gf16_short_ct mqom3_cat3_gf16_short_ot mqom3_cat3_gf2_shorter_ct mqom3_cat3_gf2_shorter_ot mqom3_cat5_gf16_fast_ct mqom3_cat5_gf16_fast_ot mqom3_cat5_gf16_short_ct mqom3_cat5_gf16_short_ot mqom3_cat5_gf2_shorter_ct mqom3_cat5_gf2_shorter_ot SDitH3-L1-gf2-short SDitH3-L1-gf2-short-cipherpow SDitH3-L1-gf2-fast SDitH3-L1-gf2-fast-cipherpow SDitH3-L3-gf2-short SDitH3-L3-gf2-short-cipherpow SDitH3-L3-gf2-fast SDitH3-L3-gf2-fast-cipherpow SDitH3-L5-gf2-short SDitH3-L5-gf2-short-cipherpow SDitH3-L5-gf2-fast SDitH3-L5-gf2-fast-cipherpow SQIsign-p324-3 SQIsign-p500-27 SQIsign-p664-17 FAEST-128S FAEST-128F FAEST-EM-128S FAEST-EM-128F FAEST-192S FAEST-192F FAEST-EM-192S FAEST-EM-192F FAEST-256S FAEST-256F FAEST-EM-256S FAEST-EM-256F SLH_DSA_PURE_SHA2_128S SLH_DSA_PURE_SHA2_128F SLH_DSA_PURE_SHA2_192S SLH_DSA_PURE_SHA2_192F SLH_DSA_PURE_SHA2_256S SLH_DSA_PURE_SHA2_256F SLH_DSA_PURE_SHAKE_128S SLH_DSA_PURE_SHAKE_128F SLH_DSA_PURE_SHAKE_192S SLH_DSA_PURE_SHAKE_192F SLH_DSA_PURE_SHAKE_256S SLH_DSA_PURE_SHAKE_256F SLH_DSA_SHA2_224_PREHASH_SHA2_128S SLH_DSA_SHA2_224_PREHASH_SHA2_128F SLH_DSA_SHA2_224_PREHASH_SHA2_192S SLH_DSA_SHA2_224_PREHASH_SHA2_192F SLH_DSA_SHA2_224_PREHASH_SHA2_256S SLH_DSA_SHA2_224_PREHASH_SHA2_256F SLH_DSA_SHA2_224_PREHASH_SHAKE_128S SLH_DSA_SHA2_224_PREHASH_SHAKE_128F SLH_DSA_SHA2_224_PREHASH_SHAKE_192S SLH_DSA_SHA2_224_PREHASH_SHAKE_192F SLH_DSA_SHA2_224_PREHASH_SHAKE_256S SLH_DSA_SHA2_224_PREHASH_SHAKE_256F SLH_DSA_SHA2_256_PREHASH_SHA2_128S SLH_DSA_SHA2_256_PREHASH_SHA2_128F SLH_DSA_SHA2_256_PREHASH_SHA2_192S SLH_DSA_SHA2_256_PREHASH_SHA2_192F SLH_DSA_SHA2_256_PREHASH_SHA2_256S SLH_DSA_SHA2_256_PREHASH_SHA2_256F SLH_DSA_SHA2_256_PREHASH_SHAKE_128S SLH_DSA_SHA2_256_PREHASH_SHAKE_128F SLH_DSA_SHA2_256_PREHASH_SHAKE_192S SLH_DSA_SHA2_256_PREHASH_SHAKE_192F SLH_DSA_SHA2_256_PREHASH_SHAKE_256S SLH_DSA_SHA2_256_PREHASH_SHAKE_256F SLH_DSA_SHA2_384_PREHASH_SHA2_128S SLH_DSA_SHA2_384_PREHASH_SHA2_128F SLH_DSA_SHA2_384_PREHASH_SHA2_192S SLH_DSA_SHA2_384_PREHASH_SHA2_192F SLH_DSA_SHA2_384_PREHASH_SHA2_256S SLH_DSA_SHA2_384_PREHASH_SHA2_256F SLH_DSA_SHA2_384_PREHASH_SHAKE_128S SLH_DSA_SHA2_384_PREHASH_SHAKE_128F SLH_DSA_SHA2_384_PREHASH_SHAKE_192S SLH_DSA_SHA2_384_PREHASH_SHAKE_192F SLH_DSA_SHA2_384_PREHASH_SHAKE_256S SLH_DSA_SHA2_384_PREHASH_SHAKE_256F SLH_DSA_SHA2_512_PREHASH_SHA2_128S SLH_DSA_SHA2_512_PREHASH_SHA2_128F SLH_DSA_SHA2_512_PREHASH_SHA2_192S SLH_DSA_SHA2_512_PREHASH_SHA2_192F SLH_DSA_SHA2_512_PREHASH_SHA2_256S SLH_DSA_SHA2_512_PREHASH_SHA2_256F SLH_DSA_SHA2_512_PREHASH_SHAKE_128S SLH_DSA_SHA2_512_PREHASH_SHAKE_128F SLH_DSA_SHA2_512_PREHASH_SHAKE_192S SLH_DSA_SHA2_512_PREHASH_SHAKE_192F SLH_DSA_SHA2_512_PREHASH_SHAKE_256S SLH_DSA_SHA2_512_PREHASH_SHAKE_256F SLH_DSA_SHA2_512_224_PREHASH_SHA2_128S SLH_DSA_SHA2_512_224_PREHASH_SHA2_128F SLH_DSA_SHA2_512_224_PREHASH_SHA2_192S SLH_DSA_SHA2_512_224_PREHASH_SHA2_192F SLH_DSA_SHA2_512_224_PREHASH_SHA2_256S SLH_DSA_SHA2_512_224_PREHASH_SHA2_256F SLH_DSA_SHA2_512_224_PREHASH_SHAKE_128S SLH_DSA_SHA2_512_224_PREHASH_SHAKE_128F SLH_DSA_SHA2_512_224_PREHASH_SHAKE_192S SLH_DSA_SHA2_512_224_PREHASH_SHAKE_192F SLH_DSA_SHA2_512_224_PREHASH_SHAKE_256S SLH_DSA_SHA2_512_224_PREHASH_SHAKE_256F SLH_DSA_SHA2_512_256_PREHASH_SHA2_128S SLH_DSA_SHA2_512_256_PREHASH_SHA2_128F SLH_DSA_SHA2_512_256_PREHASH_SHA2_192S SLH_DSA_SHA2_512_256_PREHASH_SHA2_192F SLH_DSA_SHA2_512_256_PREHASH_SHA2_256S SLH_DSA_SHA2_512_256_PREHASH_SHA2_256F SLH_DSA_SHA2_512_256_PREHASH_SHAKE_128S SLH_DSA_SHA2_512_256_PREHASH_SHAKE_128F SLH_DSA_SHA2_512_256_PREHASH_SHAKE_192S SLH_DSA_SHA2_512_256_PREHASH_SHAKE_192F SLH_DSA_SHA2_512_256_PREHASH_SHAKE_256S SLH_DSA_SHA2_512_256_PREHASH_SHAKE_256F SLH_DSA_SHA3_224_PREHASH_SHA2_128S SLH_DSA_SHA3_224_PREHASH_SHA2_128F SLH_DSA_SHA3_224_PREHASH_SHA2_192S SLH_DSA_SHA3_224_PREHASH_SHA2_192F SLH_DSA_SHA3_224_PREHASH_SHA2_256S SLH_DSA_SHA3_224_PREHASH_SHA2_256F SLH_DSA_SHA3_224_PREHASH_SHAKE_128S SLH_DSA_SHA3_224_PREHASH_SHAKE_128F SLH_DSA_SHA3_224_PREHASH_SHAKE_192S SLH_DSA_SHA3_224_PREHASH_SHAKE_192F SLH_DSA_SHA3_224_PREHASH_SHAKE_256S SLH_DSA_SHA3_224_PREHASH_SHAKE_256F SLH_DSA_SHA3_256_PREHASH_SHA2_128S SLH_DSA_SHA3_256_PREHASH_SHA2_128F SLH_DSA_SHA3_256_PREHASH_SHA2_192S SLH_DSA_SHA3_256_PREHASH_SHA2_192F SLH_DSA_SHA3_256_PREHASH_SHA2_256S SLH_DSA_SHA3_256_PREHASH_SHA2_256F SLH_DSA_SHA3_256_PREHASH_SHAKE_128S SLH_DSA_SHA3_256_PREHASH_SHAKE_128F SLH_DSA_SHA3_256_PREHASH_SHAKE_192S SLH_DSA_SHA3_256_PREHASH_SHAKE_192F SLH_DSA_SHA3_256_PREHASH_SHAKE_256S SLH_DSA_SHA3_256_PREHASH_SHAKE_256F SLH_DSA_SHA3_384_PREHASH_SHA2_128S SLH_DSA_SHA3_384_PREHASH_SHA2_128F SLH_DSA_SHA3_384_PREHASH_SHA2_192S SLH_DSA_SHA3_384_PREHASH_SHA2_192F SLH_DSA_SHA3_384_PREHASH_SHA2_256S SLH_DSA_SHA3_384_PREHASH_SHA2_256F SLH_DSA_SHA3_384_PREHASH_SHAKE_128S SLH_DSA_SHA3_384_PREHASH_SHAKE_128F SLH_DSA_SHA3_384_PREHASH_SHAKE_192S SLH_DSA_SHA3_384_PREHASH_SHAKE_192F SLH_DSA_SHA3_384_PREHASH_SHAKE_256S SLH_DSA_SHA3_384_PREHASH_SHAKE_256F SLH_DSA_SHA3_512_PREHASH_SHA2_128S SLH_DSA_SHA3_512_PREHASH_SHA2_128F SLH_DSA_SHA3_512_PREHASH_SHA2_192S SLH_DSA_SHA3_512_PREHASH_SHA2_192F SLH_DSA_SHA3_512_PREHASH_SHA2_256S SLH_DSA_SHA3_512_PREHASH_SHA2_256F SLH_DSA_SHA3_512_PREHASH_SHAKE_128S SLH_DSA_SHA3_512_PREHASH_SHAKE_128F SLH_DSA_SHA3_512_PREHASH_SHAKE_192S SLH_DSA_SHA3_512_PREHASH_SHAKE_192F SLH_DSA_SHA3_512_PREHASH_SHAKE_256S SLH_DSA_SHA3_512_PREHASH_SHAKE_256F SLH_DSA_SHAKE_128_PREHASH_SHA2_128S SLH_DSA_SHAKE_128_PREHASH_SHA2_128F SLH_DSA_SHAKE_128_PREHASH_SHA2_192S SLH_DSA_SHAKE_128_PREHASH_SHA2_192F SLH_DSA_SHAKE_128_PREHASH_SHA2_256S SLH_DSA_SHAKE_128_PREHASH_SHA2_256F SLH_DSA_SHAKE_128_PREHASH_SHAKE_128S SLH_DSA_SHAKE_128_PREHASH_SHAKE_128F SLH_DSA_SHAKE_128_PREHASH_SHAKE_192S SLH_DSA_SHAKE_128_PREHASH_SHAKE_192F SLH_DSA_SHAKE_128_PREHASH_SHAKE_256S SLH_DSA_SHAKE_128_PREHASH_SHAKE_256F SLH_DSA_SHAKE_256_PREHASH_SHA2_128S SLH_DSA_SHAKE_256_PREHASH_SHA2_128F SLH_DSA_SHAKE_256_PREHASH_SHA2_192S SLH_DSA_SHAKE_256_PREHASH_SHA2_192F SLH_DSA_SHAKE_256_PREHASH_SHA2_256S SLH_DSA_SHAKE_256_PREHASH_SHA2_256F SLH_DSA_SHAKE_256_PREHASH_SHAKE_128S SLH_DSA_SHAKE_256_PREHASH_SHAKE_128F SLH_DSA_SHAKE_256_PREHASH_SHAKE_192S SLH_DSA_SHAKE_256_PREHASH_SHAKE_192F SLH_DSA_SHAKE_256_PREHASH_SHAKE_256S SLH_DSA_SHAKE_256_PREHASH_SHAKE_256F 

Signature Details:
  Name: ML-DSA-44
  Version: FIPS204
  Claimed NIST level: 2
  Is EUF-CMA: true
  Is SUF-CMA: true
  Supports context string: true
  Length public key (bytes): 1312
  Length secret key (bytes): 2560
  Maximum length signature (bytes): 2420

Signer public key:
07 E9 90 8F 5C 6E 2B F9 ... A5 50 D1 DE 35 35 29 01 

It took 1 millisecs to generate the key pair.
It took 1 millisecs to sign the message.
It took 0 millisecs to verify the signature.

Signature:
76 39 52 2C 23 4A EF 4E ... 00 00 00 00 0F 1C 2C 42 

Valid signature? true
```

#### 3) Rand example

##### Windows

```
$ javac -cp target/liboqs-java.jar examples\RandExample.java
$ java -cp "target/liboqs-java.jar;examples\" RandExample
```

##### Linux/MacOS
```
javac -cp target/liboqs-java.jar examples/RandExample.java
java -cp target/liboqs-java.jar:examples/ RandExample
```

```
OpenSSL:		17 AF CC AC 32 7A 56 A3 69 B6 05 F0 9B 4B C5 27 75 41 62 68 DB 2C 1D 0E 63 8F BA 17 D4 BF 7D B7 
System (default):	9F A6 B2 5A F3 25 1E 1F 73 F2 A6 71 A2 D2 F0 9B 6E 7E 5F A9 A0 A9 2C 9C 56 FD 21 1F 74 DE AE 3F 
```


## Troubleshooting
* __Compiler errors__

    * Cannot find `jni.h`:
        ```
        fatal error: jni.h: No such file or directory
            2 | #include <jni.h>
        compilation terminated.
        ```
        Try setting the `JAVA_HOME` environment variable.
        Then, try `ls $JAVA_HOME` to check whether the directory is empty or has contents. If it is empty, set `JAVA_HOME` to a correct JDK.

    * Cannot find `oqs/oqs.h`
        ```
        fatal error: oqs.h: No such file or directory
            5 | #include <oqs/oqs.h>
        compilation terminated.
        ```
        Try providing the `-Dliboqs.include.dir` and `-Dliboqs.lib.dir` command line options to maven as mentioned in the [build instructions](https://github.com/open-quantum-safe/liboqs-java#building-the-java-oqs-wrapper).

* __Runtime errors__
    * If Java cannot find native library:
        ```
          Exception in thread "main" java.lang.ExceptionInInitializerError
            at ...
          Caused by: java.lang.NullPointerException
            at org.openquantumsafe.Common.loadNativeLibrary(Common.java:51)
            at ...
        ```
        try passing to the java library path the directory that contains the native library (e.g., `java -Djava.library.path=src/main/resources/ -cp target/liboqs-java.jar:examples/ KEMExample`).
    
    * If Java cannot find `liboqs`:
        ```
        Exception in thread "main" java.lang.UnsatisfiedLinkError:
            ./liboqs-java/build/liboqs-jni.so: liboqs.so.0: cannot open shared object file: No such file or directory
        ```
        On Linux, try setting the `LD_LIBRARY_PATH` environment variable with the installation location of the `liboqs` shared library, i.e.,
        ```
        export LD_LIBRARY_PATH="$LD_LIBRARY_PATH:/usr/local/lib"
        ```
        On macOS, the corresponding environment variable is `DYLD_LIBRARY_PATH`.
        
    * If a hotspot "irrecoverable stack overflow" error is shown:
        ```
        An irrecoverable stack overflow has occurred.
        Please check if any of your loaded .so files has enabled executable stack (see man page execstack(8))
        #
        # A fatal error has been detected by the Java Runtime Environment:
        ```
        This could happen for algorithms that use a large stack size. Try adding the `-Xss` option to specify a different thread stack size. For example, `-Xss5m`.

    * If Java 24 or later warns about a restricted method when `liboqs-java` loads its native library:
        ```
        WARNING: A restricted method in java.lang.System has been called
        WARNING: java.lang.System::loadLibrary has been called by org.openquantumsafe.Common in an unnamed module
        WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
        WARNING: Restricted methods will be blocked in a future release unless native access is enabled
        ```
        add `--enable-native-access=ALL-UNNAMED` to the `java` command, for example `java --enable-native-access=ALL-UNNAMED -cp target/liboqs-java.jar:examples/ KEMExample`. Older Java versions may not recognize this option, so add it only where the warning appears.


## Team
The Open Quantum Safe project is led by [Douglas Stebila](https://www.douglas.stebila.ca/research/) and [Michele Mosca](http://faculty.iqc.uwaterloo.ca/mmosca/) at the University of Waterloo.

Contributors to the liboqs-java wrapper include:
* Dimitris Mouris ([@jimouris](https://github.com/jimouris)) (University of Delaware)
* Christian Paquin ([@christianpaquin](https://github.com/christianpaquin)) (Microsoft Research)

## License
`liboqs-java` is licensed under the MIT License; see [LICENSE](./LICENSE) for details.


[KEM-overview]: ./images/KEM.png
[DS-overview]: ./images/digital-signature.png
