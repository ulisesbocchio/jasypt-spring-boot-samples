package demo;

import com.ulisesbocchio.jasyptspringboot.EncryptablePropertyResolver;
import com.ulisesbocchio.jasyptspringboot.crypto.JasyptCompatiblePBEConfig;
import com.ulisesbocchio.jasyptspringboot.crypto.JasyptCompatiblePBEStringEncryptor;
import com.ulisesbocchio.jasyptspringboot.crypto.NoIvGenerator;
import com.ulisesbocchio.jasyptspringboot.crypto.RandomSaltGenerator;

/**
 * @author Ulises Bocchio
 */
class MyEncryptablePropertyResolver implements EncryptablePropertyResolver {


    private final JasyptCompatiblePBEStringEncryptor encryptor;

    public MyEncryptablePropertyResolver(String password) {
        JasyptCompatiblePBEConfig config = new JasyptCompatiblePBEConfig();
        config.setPasswordCharArray(password.toCharArray());
        config.setAlgorithm("PBEWithMD5AndDES");
        config.setKeyObtentionIterations(1000);
        config.setProviderName("SunJCE");
        config.setSaltGenerator(new RandomSaltGenerator());
        config.setIvGenerator(new NoIvGenerator());
        config.setStringOutputType("base64");
        this.encryptor = new JasyptCompatiblePBEStringEncryptor(config);
    }

    @Override
    public String resolvePropertyValue(String value) {
        if (value != null && value.startsWith("{cipherr}")) {
            return encryptor.decrypt(value.substring("{cipherr}".length()));
        }
        return value;
    }
}
