package poly.edu.config;

import poly.edu.config.AppProperties;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppProperties {

    private Upload upload = new Upload();
    private Bank bank = new Bank();

    @Getter
    @Setter
    public static class Upload {
        private String dir = "uploads";
    }

    @Getter
    @Setter
    public static class Bank {
        private String name;
        private String account;
        private String holder;
        private String branch;
        private String qrImage;
    }
}
