package co.selim.vertx_avaje_inject.web;

import io.avaje.jsonb.Jsonb;
import io.vertx.ext.web.RoutingContext;

public final class Request {

  private final RoutingContext routingContext;

  private Request(RoutingContext routingContext) {
    this.routingContext = routingContext;
  }

  public static Request request(RoutingContext routingContext) {
    return new Request(routingContext);
  }

  public <T> T getBodyAsPojo(Class<T> pojoClass) {
    String json = routingContext.body().asString();
    return Jsonb.instance()
      .type(pojoClass)
      .fromJson(json);
  }
}
