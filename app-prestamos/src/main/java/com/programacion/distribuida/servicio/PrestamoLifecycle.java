package com.programacion.distribuida.servicio;


import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import io.vertx.ext.consul.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.InetAddress;
import java.util.UUID;

@ApplicationScoped
public class PrestamoLifecycle {

    @Inject
    @ConfigProperty(name = "consul.host", defaultValue = "127.0.0.1")
    String consulHost;

    @Inject
    @ConfigProperty(name = "consul.port", defaultValue = "8500")
    Integer consulPort;

    @Inject
    @ConfigProperty(name = "quarkus.http.port", defaultValue = "8080")
    Integer appPort;

    String serviceId;

    public void init(@Observes StartupEvent event, Vertx vertx) {
        try {
            ConsulClient client = ConsulClient.create(
                    vertx,
                    new ConsulClientOptions()
                            .setHost(consulHost)
                            .setPort(consulPort)
            );

            serviceId = UUID.randomUUID().toString();
            String ip = InetAddress.getLocalHost().getHostAddress();

            String healthUrl = String.format("http://%s:%d/q/health", ip, appPort);

            CheckOptions check = new CheckOptions()
                    .setHttp(healthUrl)
                    .setInterval("10s")
                    .setDeregisterAfter("20s");

            ServiceOptions service = new ServiceOptions()
                    .setName("app-prestamos")
                    .setId(serviceId)
                    .setAddress(ip)
                    .setPort(appPort)
                    .setCheckOptions(check);

            client.registerService(service);
            System.out.println("Prestamos registered in Consul");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stop(@Observes ShutdownEvent event, Vertx vertx) {
        ConsulClient client = ConsulClient.create(
                vertx,
                new ConsulClientOptions()
                        .setHost(consulHost)
                        .setPort(consulPort)
        );

        client.deregisterService(serviceId);
        System.out.println("Prestamos deregistered from Consul");
    }
}
