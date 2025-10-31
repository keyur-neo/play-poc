package modules;

import com.google.inject.AbstractModule;
import io.r2dbc.h2.H2ConnectionConfiguration;
import io.r2dbc.h2.H2ConnectionFactory;
import io.r2dbc.spi.ConnectionFactory;

public class DatabaseModule extends AbstractModule {
    @Override
    protected void configure() {
        ConnectionFactory connectionFactory = new H2ConnectionFactory(
                H2ConnectionConfiguration.builder()
                        .url("mem:userdb;DB_CLOSE_DELAY=-1")
                        .username("sa")
                        .build()
        );
        bind(ConnectionFactory.class).toInstance(connectionFactory);
    }
}
