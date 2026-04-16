package co.selim.vertx_avaje_inject.web;

import io.avaje.config.Config;
import io.avaje.inject.Prototype;
import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.FaviconHandler;
import io.vertx.ext.web.handler.LoggerFormat;
import io.vertx.ext.web.handler.LoggerHandler;
import io.vertx.ext.web.handler.StaticHandler;
import jakarta.inject.Inject;

import java.util.Set;

@Prototype
public class HttpVerticle extends VerticleBase {

  private final Set<HttpHandler.ApiHandler> apiHandlers;
  private final ApiFailureHandler apiFailureHandler;

  @Inject
  public HttpVerticle(
    Set<HttpHandler.ApiHandler> apiHandlers,
    ApiFailureHandler apiFailureHandler
  ) {
    this.apiHandlers = apiHandlers;
    this.apiFailureHandler = apiFailureHandler;
  }

  @Override
  public Future<?> start() {
    Router router = Router.router(vertx);
    router.route()
      .handler(LoggerHandler.create(LoggerFormat.TINY));

    Router apiRouter = Router.router(vertx);
    apiRouter.route()
      .failureHandler(apiFailureHandler);
    apiHandlers.forEach(handler ->
      handler.init(apiRouter)
    );

    router
      .route("/api/*")
      .subRouter(apiRouter);

    router.route()
      .handler(StaticHandler.create());

    return vertx.createHttpServer()
      .requestHandler(router)
      .listen(Config.getInt("server.port"));
  }
}
