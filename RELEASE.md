liboqs-java version 0.4.0
=========================

About
-----

The **Open Quantum Safe (OQS) project** has the goal of developing and prototyping quantum-resistant cryptography. More information on OQS can be found on our website: https://openquantumsafe.org/ and on Github at https://github.com/open-quantum-safe/.

**liboqs** is an open source C library for quantum-resistant cryptographic algorithms. See more about liboqs at [https://github.com/open-quantum-safe/liboqs/](https://github.com/open-quantum-safe/liboqs/), including a list of supported algorithms.

**liboqs-java** is an open source Java wrapper for the liboqs C library for quantum-resistant cryptographic algorithms. Details about liboqs-java can be found in [README.md](https://github.com/open-quantum-safe/liboqs-java/blob/master/README.md). See in particular limitations on intended use.

Release notes
=============

The initial release of liboqs-java was released on July 8, 2020. Its release page on GitHub is https://github.com/open-quantum-safe/liboqs-java/releases/tag/0.1.0.

Release 0.2.0 from January 2025 added support for Signature and Verify API's which accept a Context String.

Release 0.3.0 from April 2025 added a KEM API for deterministically generating a keypair from a seed. This function is currently supported only for the ML-KEM algorithm.

Release 0.4.0 from December 2026 accompanies liboqs 0.17.0. Use it with liboqs 0.17.0 or later: liboqs 0.17.0 fixed several memory-safety bugs in signature verification, including in LMS, which liboqs-java now wraps. Release 0.4.0 adds:

- Derandomized encapsulation from a seed, `KeyEncapsulation.encap_secret(public_key, seed)`, currently supported only for ML-KEM.
- Verification of stateful hash-based signatures (XMSS, XMSS^MT and LMS/HSS) through the new `StatefulSignature` and `StatefulSigs` classes. Stateful key generation and signing are deliberately not wrapped. liboqs disables these algorithms by default; see README.md for how to enable them.
- `Common.oqs_version()`, which returns the version of liboqs that liboqs-java is linked against, and the signature properties `is_euf_cma()`, `is_suf_cma()` and `supports_ctx_str()`.
- Support for building on Windows.

It also fixes crashes and memory-safety bugs in the native code. A null algorithm name or context string no longer crashes the JVM. Using a `Signature` or `KeyEncapsulation` after disposing of it throws `IllegalStateException` instead of using freed memory, and disposing of it twice is harmless. Generating a keypair into a secret key of the wrong length no longer writes past the end of the native buffer. liboqs is now initialized with `OQS_init()` when the native library is loaded.
