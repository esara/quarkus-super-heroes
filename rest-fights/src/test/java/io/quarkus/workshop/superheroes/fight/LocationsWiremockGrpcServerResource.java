package io.quarkus.workshop.superheroes.fight;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.wiremock.grpc.GrpcExtensionFactory;
import org.wiremock.grpc.dsl.WireMockGrpcService;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import io.quarkus.test.common.QuarkusTestResourceLifecycleManager.TestInjector.AnnotatedAndMatchesType;

import io.quarkus.workshop.superheroes.location.grpc.LocationsGrpc;
import io.quarkus.workshop.superheroes.location.grpc.LocationServiceProto;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.google.protobuf.DescriptorProtos;
import com.google.protobuf.Descriptors.FileDescriptor;

/**
 * Quarkus {@link QuarkusTestResourceLifecycleManager} wrapping a {@link WireMockServer}, {@link WireMock}, or {@link WireMockGrpcService}, while binding its base url to the locations services, and exposing it to tests that want to inject it via {@link InjectGrpcWireMock}.
 *
 * @see InjectGrpcWireMock
 */
public class LocationsWiremockGrpcServerResource implements QuarkusTestResourceLifecycleManager {
  private static final Path WIREMOCK_ROOT = Path.of("target", "test-classes", "wiremock");

  private final WireMockServer wireMockServer;

  public LocationsWiremockGrpcServerResource() {
    createGrpcDescriptorSet();
    this.wireMockServer = new WireMockServer(
      wireMockConfig()
        .dynamicPort()
        .withRootDirectory(WIREMOCK_ROOT.toString())
        .extensions(new GrpcExtensionFactory())
    );
  }

  @Override
  public Map<String, String> start() {
    this.wireMockServer.start();

    var port = getPort();

    return Map.of(
      "quarkus.grpc.clients.locations.host", "localhost",
      "quarkus.grpc.clients.locations.port", String.valueOf(port),
      "quarkus.grpc.clients.locations.test-port", String.valueOf(port)
    );
  }

  @Override
  public void stop() {
    this.wireMockServer.stop();
  }

  @Override
  public void inject(TestInjector testInjector) {
    testInjector.injectIntoFields(
      new WireMockGrpcService(new WireMock(getPort()), LocationsGrpc.SERVICE_NAME),
      new AnnotatedAndMatchesType(InjectGrpcWireMock.class, WireMockGrpcService.class)
    );
  }

  private int getPort() {
    return this.wireMockServer.isHttpsEnabled() ?
           this.wireMockServer.httpsPort() :
           this.wireMockServer.port();
  }

  private static void createGrpcDescriptorSet() {
    var descriptorSet = DescriptorProtos.FileDescriptorSet.newBuilder();
    addFileDescriptor(descriptorSet, LocationServiceProto.getDescriptor(), new HashSet<>());

    var descriptorPath = WIREMOCK_ROOT.resolve("grpc").resolve("locations.dsc");
    try {
      Files.createDirectories(descriptorPath.getParent());
      try (var output = Files.newOutputStream(descriptorPath)) {
        descriptorSet.build().writeTo(output);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Unable to create WireMock gRPC descriptor set", e);
    }
  }

  private static void addFileDescriptor(
    DescriptorProtos.FileDescriptorSet.Builder descriptorSet,
    FileDescriptor fileDescriptor,
    Set<String> includedFiles
  ) {
    if (!includedFiles.add(fileDescriptor.getName())) {
      return;
    }

    fileDescriptor.getDependencies().forEach(dependency -> addFileDescriptor(descriptorSet, dependency, includedFiles));
    descriptorSet.addFile(fileDescriptor.toProto());
  }
}
