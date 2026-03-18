package co.selim.vertx_avaje_inject.web;

import gg.jte.CodeResolver;
import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.output.Utf8ByteOutput;
import gg.jte.resolve.DirectoryCodeResolver;
import io.avaje.config.Config;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.HttpHeaders;
import io.vertx.ext.web.RoutingContext;

import java.nio.file.Path;
import java.util.Map;

public final class Template {

  private static final CharSequence TEXT_HTML =
    HttpHeaders.createOptimized("text/html; charset=utf-8");

  private static final TemplateEngine templateEngine;
  private String templateName;
  private Map<String, Object> model;

  static {
    boolean precompileTemplates = Config.getAsOptional("jte.precompiled", Boolean::parseBoolean)
      .orElse(true);
    if (precompileTemplates) {
      templateEngine = TemplateEngine.createPrecompiled(ContentType.Html);
    } else {
      CodeResolver codeResolver = new DirectoryCodeResolver(Path.of("src/main/resources/web"));
      templateEngine = TemplateEngine.create(codeResolver, ContentType.Html);
    }
    templateEngine.setBinaryStaticContent(true);
  }

  private Template(String templateName, Map<String, Object> model) {
    this.templateName = templateName;
    this.model = model;
  }

  public static Template template(String templateName, Map<String, Object> model) {
    return new Template(templateName, model);
  }

  public void send(RoutingContext ctx) {
    Utf8ByteOutput output = new Utf8ByteOutput();
    templateEngine.render(templateName + ".jte", model, output);
    Buffer buffer = Buffer.buffer(output.getContentLength());
    try {
      output.writeTo(buffer::appendBytes);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    ctx.response()
      .putHeader(HttpHeaders.CONTENT_TYPE, TEXT_HTML)
      .end(buffer);
  }
}
