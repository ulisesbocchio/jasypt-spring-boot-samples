# Component encryptor integration

Follow `../AGENTS.md` and the sibling library guide referenced there.

- Keep the tested cases in `README.md` aligned with `ComponentEncryptorDemoApplicationTest`.
- Preserve the named `@Component` with constructor injection. Replacing it with a factory method, adding `@Primary`, or mocking the encryptor would hide the early-creation/type-injection regressions this sample protects.
- Preserve both the encrypted environment-variable fixture and the application-file value, including direct/relaxed property lookups and the service's same-instance assertion.
- Use only synthetic fixtures. The demo logs decrypted values; never supply real credentials.
- The explicit cipher settings belong to this sample's custom encryptor. Do not change them or re-encrypt fixtures merely because the library's defaults change.
- Run this module from the samples root with `mvn -pl jasypt-spring-boot-demo-custom-encryptor-component -am test` and the installed-library version override documented in the root README.
