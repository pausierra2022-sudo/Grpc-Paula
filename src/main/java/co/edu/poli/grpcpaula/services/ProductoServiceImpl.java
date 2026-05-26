package co.edu.poli.grpcpaula.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.grpc.server.service.GrpcService;

import com.google.protobuf.Empty;

import co.edu.poli.grpcpaula.mapper.ProductoMapper;
import co.edu.poli.grpcpaula.model.Producto;
import co.edu.poli.grpcpaula.proto.ProductoProto;
import co.edu.poli.grpcpaula.proto.ProductoServiceGrpc;
import co.edu.poli.grpcpaula.repositories.ProductoRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

@GrpcService
public class ProductoServiceImpl extends ProductoServiceGrpc.ProductoServiceImplBase {

  @Autowired
  private ProductoRepository repo;

  @Autowired
  private ProductoMapper mapper;

  @Override
  public void create(ProductoProto.Producto req, StreamObserver<ProductoProto.Producto> resp) {
    Producto saved = repo.save(mapper.toEntity(req));
    resp.onNext(mapper.toProto(saved));
    resp.onCompleted();
  }

  @Override
  public void get(ProductoProto.ProductoId req, StreamObserver<ProductoProto.Producto> resp) {
    Optional<Producto> p = repo.findById(req.getId());

    if (p.isEmpty()) {
      resp.onError(Status.NOT_FOUND
          .withDescription("Producto con ID " + req.getId() + " no encontrado")
          .asRuntimeException());
      return;
    }

    resp.onNext(mapper.toProto(p.get()));
    resp.onCompleted();
  }

  @Override
  public void update(ProductoProto.Producto req, StreamObserver<ProductoProto.Producto> resp) {
    Optional<Producto> p = repo.findById(req.getId());

    if (p.isEmpty()) {
      resp.onError(Status.NOT_FOUND
          .withDescription("Producto con ID " + req.getId() + " no encontrado")
          .asRuntimeException());
      return;
    }

    Producto saved = repo.save(mapper.toEntity(req));
    resp.onNext(mapper.toProto(saved));
    resp.onCompleted();
  }

  @Override
  public void delete(ProductoProto.ProductoId req, StreamObserver<ProductoProto.Producto> resp) {
    Optional<Producto> p = repo.findById(req.getId());

    if (p.isEmpty()) {
      resp.onError(Status.NOT_FOUND
          .withDescription("Producto con ID " + req.getId() + " no encontrado")
          .asRuntimeException());
      return;
    }

    repo.deleteById(req.getId());
    resp.onNext(mapper.toProto(p.get()));
    resp.onCompleted();
  }

  @Override
  public void list(Empty req, StreamObserver<ProductoProto.Productos> resp) {
    List<ProductoProto.Producto> items =
        repo.findAll().stream()
            .map(mapper::toProto)
            .collect(Collectors.toList());

    ProductoProto.Productos result = ProductoProto.Productos.newBuilder()
        .addAllItems(items)
        .build();

    resp.onNext(result);
    resp.onCompleted();
  }
}
