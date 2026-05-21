import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.main.Main;

public class PedidoRoute extends RouteBuilder {

    public static void main(String[] args) throws Exception {
        Main main = new Main();
        main.configure().addRoutesBuilder(new PedidoRoute());
        main.run();
    }

    @Override
    public void configure() throws Exception {

        // ─── RUTA PRODUCTORA ───────────────────────────────────────────
        // Lee el archivo JSON de input/ y lo publica en RabbitMQ
        from("file:input?noop=true&include=.*\\.json")
                .log(">>> [PRODUCTOR] Archivo detectado: ${file:name}")
                .convertBodyTo(String.class)
                .to("rabbitmq:integracion.pedidos.creados"
                        + "?hostname=localhost"
                        + "&portNumber=5672"
                        + "&username=admin"
                        + "&password=Andres.511"
                        + "&autoDelete=false"
                        + "&queue=integracion.pedidos.creados"
                        + "&exchangeType=direct"
                        + "&declare=true")
                .log(">>> [PRODUCTOR] Mensaje publicado en RabbitMQ: ${file:name}");

        // ─── RUTA CONSUMIDORA ──────────────────────────────────────────
        // Lee el mensaje desde RabbitMQ y lo guarda en output/

        from("rabbitmq:integracion.pedidos.creados"
                + "?hostname=localhost"
                + "&portNumber=5672"
                + "&username=admin"
                + "&password=Andres.511"
                + "&autoDelete=false"
                + "&queue=integracion.pedidos.creados"
                + "&exchangeType=direct"
                + "&declare=true")
                .log(">>> [CONSUMIDOR] Mensaje recibido desde RabbitMQ:")
                .log(">>> ${body}")
                .to("file:output?fileName=pedido-procesado-${date:now:yyyyMMdd-HHmmss}.json")
                .log(">>> [CONSUMIDOR] Mensaje guardado en output/");
    }
}