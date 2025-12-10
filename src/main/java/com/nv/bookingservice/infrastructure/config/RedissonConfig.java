package com.nv.bookingservice.infrastructure.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.ClusterServersConfig;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @author Tieppv
 * @date 4/24/2025 - 11:10 AM
 * Description: Redisson Configuration
 */
@Configuration
public class RedissonConfig {
    @Value("${spring.data.redis.cluster.enabled}")
    private boolean isClusterEnabled;

    @Value("${spring.data.redis.host}")
    private String redisHost;

    @Value("${spring.data.redis.port}")
    private int redisPort;

    @Value("${spring.data.redis.database}")
    private int redisDatabase;

    @Value("${spring.data.redis.password:}")
    private String redisPassword;

    @Value("#{'${spring.data.redis.cluster.nodes}'.split(',')}")
    private List<String> clusterNodes;

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient() {
        Config config = new Config();

        if (isClusterEnabled) {
            ClusterServersConfig clusterConfig = config.useClusterServers();
            clusterNodes.forEach(node -> {
                String address = node.trim();
                if (!address.startsWith("redis://")) {
                    address = "redis://" + address;
                }
                clusterConfig.addNodeAddress(address);
            });

            if (!redisPassword.isEmpty()) {
                clusterConfig.setPassword(redisPassword);
            }

        } else {
            String address = "redis://" + redisHost + ":" + redisPort;
            SingleServerConfig singleConfig = config.useSingleServer()
                    .setAddress(address)
                    .setDatabase(redisDatabase);

            if (!redisPassword.isEmpty()) {
                singleConfig.setPassword(redisPassword);
            }
        }
        return Redisson.create(config);
    }
}
