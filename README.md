# Notification Library

Libreria de notificaciones en Java, agnostica a frameworks, extensible y bien estructurada. Permite enviar mensajes por distintos canales (Email, SMS, Push, Slack) sin depender de implementaciones concretas de proveedores.

## Caracteristicas

- **Cero dependencias en runtime** — solo tipos del JDK
- **Framework-agnostic** — no depende de Spring, Quarkus, ni ningun otro framework
- **Extensible** — agregar un nuevo canal sin modificar codigo existente
- **Inmutable** — todos los modelos son inmutables con copias defensivas
- **Thread-safe** — modelos inmutables, registry con `ConcurrentHashMap`, tests de concurrencia incluidos
- **SPI/ServiceLoader** — auto-descubrimiento de canales de terceros via `META-INF/services`
- **JPMS** — `module-info.java` con exports explicitos y `uses` para ServiceLoader

## Quick Start

### 1. Agregar la dependencia

```xml
<dependency>
    <groupId>com.notifications</groupId>
    <artifactId>notification-library</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. Implementar un Provider

Cada canal requiere una implementacion de su interfaz Provider que conecte con el servicio real (SMTP, Twilio, FCM, etc.):

```java
public class SmtpEmailProvider implements EmailProvider {
    @Override
    public void sendEmail(String from, String to, String subject, String body, String contentType) {
        // Integrar con JavaMail, SendGrid, AWS SES, etc.
    }
}
```

### 3. Registrar canales y enviar

```java
// Crear providers (implementaciones propias)
EmailProvider emailProvider = new SmtpEmailProvider();
SmsProvider smsProvider = new TwilioSmsProvider();

// Registrar canales
ChannelRegistry registry = new ChannelRegistry();
registry.register(new EmailSender(emailProvider));
registry.register(new SmsSender(smsProvider));

// Crear servicio
NotificationService service = new NotificationService(registry);

// Enviar email
EmailNotification email = EmailNotification.builder()
        .recipient("usuario@ejemplo.com")
        .from("noreply@miapp.com")
        .subject("Bienvenido")
        .message("Gracias por registrarte.")
        .build();

NotificationResult result = service.send("email", email);
```

## Configuracion de Canales

### Email

```java
EmailNotification email = EmailNotification.builder()
        .recipient("usuario@ejemplo.com")      // Requerido, email valido
        .from("noreply@miapp.com")              // Requerido, email valido
        .subject("Asunto del correo")           // Requerido
        .message("<h1>Hola</h1>")               // Requerido
        .contentType("text/html")               // Opcional, default: "text/plain"
        .cc(List.of("copia@ejemplo.com"))       // Opcional
        .bcc(List.of("oculto@ejemplo.com"))     // Opcional
        .build();
```

**Provider a implementar:** `EmailProvider.sendEmail(String from, String to, String subject, String body, String contentType)`

### SMS

```java
SmsNotification sms = SmsNotification.builder()
        .recipient("+5215512345678")            // Requerido
        .phoneNumber("+5215512345678")          // Requerido, formato E.164
        .message("Tu codigo es 123456")         // Requerido, max 160 caracteres
        .build();
```

**Provider a implementar:** `SmsProvider.sendSms(String phoneNumber, String message)`

**Validaciones:** Numero en formato E.164 (`+[pais][numero]`), mensaje maximo 160 caracteres (estandar GSM).

### Push

```java
PushNotification push = PushNotification.builder()
        .recipient("user-123")                  // Requerido
        .deviceToken("fcm-token-abc")           // Requerido
        .title("Nuevo Pedido")                  // Requerido
        .message("Tu pedido #456 fue enviado")  // Requerido
        .data(Map.of("orderId", "456"))         // Opcional, payload key-value
        .build();
```

**Provider a implementar:** `PushProvider.sendPush(String deviceToken, String title, String body, Map<String, String> data)`

### Slack

```java
SlackNotification slack = SlackNotification.builder()
        .recipient("#general")                  // Requerido
        .webhookUrl("https://hooks.slack.com/services/T00/B00/xxx")  // Requerido
        .slackChannel("#general")               // Requerido
        .message("*Deploy* completado")         // Requerido, soporta Slack markdown
        .build();
```

**Provider a implementar:** `SlackProvider.sendMessage(String webhookUrl, String channel, String message)`

## Envio Multi-canal

Para enviar una notificacion a multiples canales en una sola llamada:

```java
Notification notification = Notification.builder()
        .recipient("usuario@ejemplo.com")
        .message("Alerta de seguridad")
        .channels(List.of("email", "sms", "push"))
        .build();

List<NotificationResult> results = service.sendAll(notification);

for (NotificationResult result : results) {
    if (!result.isSuccess()) {
        System.err.println("Fallo en " + result.getChannel() + ": " + result.getMessage());
    }
}
```

`sendAll()` captura fallos parciales: si un canal falla, los demas continuan enviandose.

## Como Extender con un Nuevo Canal

Agregar un canal nuevo (ej. WhatsApp) requiere **3 clases** y **cero modificaciones** a codigo existente:

### Paso 1: Crear el modelo de notificacion

```java
public class WhatsAppNotification extends Notification {
    private final String phoneNumber;

    private WhatsAppNotification(Builder builder) {
        super(builder);
        this.phoneNumber = builder.phoneNumber;
    }

    public String getPhoneNumber() { return phoneNumber; }

    public static Builder builder() { return new Builder(); }

    public static class Builder extends Notification.Builder<Builder> {
        private String phoneNumber;

        public Builder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }

        @Override
        public WhatsAppNotification build() {
            return new WhatsAppNotification(this);
        }
    }
}
```

### Paso 2: Crear la interfaz del provider

```java
public interface WhatsAppProvider {
    void sendWhatsApp(String phoneNumber, String message);
}
```

### Paso 3: Crear el sender

```java
public class WhatsAppSender extends AbstractNotificationSender<WhatsAppNotification> {
    private final WhatsAppProvider provider;

    public WhatsAppSender(WhatsAppProvider provider) {
        super(WhatsAppNotification.class);
        this.provider = provider;
    }

    @Override
    public String getChannel() { return "whatsapp"; }

    @Override
    protected void validate(WhatsAppNotification notification) {
        requireNonBlank(notification.getPhoneNumber(), "Phone number");
        requireNonBlank(notification.getMessage(), "Message");
    }

    @Override
    protected void doSend(WhatsAppNotification notification) {
        provider.sendWhatsApp(notification.getPhoneNumber(), notification.getMessage());
    }
}
```

### Paso 4: Registrar (manual)

```java
registry.register(new WhatsAppSender(myWhatsAppProvider));
```

### Alternativa: Auto-descubrimiento via SPI (para senders auto-configurables)

Si el sender puede construirse sin argumentos (por ejemplo, lee configuracion de variables de entorno), puede auto-descubrirse:

```java
// En META-INF/services/com.notifications.core.NotificationSender
com.mycompany.WhatsAppSender
```

```java
// O en module-info.java del modulo del tercero
module com.mycompany.whatsapp {
    requires com.notifications;
    provides com.notifications.core.NotificationSender
        with com.mycompany.WhatsAppSender;
}
```

```java
// El consumidor descubre automaticamente
ChannelRegistry registry = new ChannelRegistry();
registry.discoverSenders();  // auto-registra senders del classpath/modulepath
```

## Manejo de Errores

La libreria usa una jerarquia de excepciones clara:

```
RuntimeException
  └── NotificationException              (base para todos los errores)
        ├── ValidationException          (datos invalidos: email, telefono, campos vacios)
        ├── SendException                (fallo del provider: red, autenticacion)
        └── ChannelNotFoundException     (canal no registrado)
```

- **ValidationException**: se lanza antes de intentar el envio (fail fast)
- **SendException**: se lanza cuando el provider falla durante el envio real
- **ChannelNotFoundException**: se lanza cuando se intenta enviar por un canal no registrado

```java
try {
    service.send("email", emailNotification);
} catch (ValidationException e) {
    // Datos invalidos: corregir input
} catch (SendException e) {
    // Fallo de envio: reintentar o loguear
} catch (ChannelNotFoundException e) {
    // Canal no registrado: verificar configuracion
}
```

## Seguridad: Manejo de Credenciales

La libreria **no almacena ni gestiona credenciales directamente**. Las credenciales son responsabilidad de la implementacion del Provider.

**Recomendaciones:**

1. **Variables de entorno**: Cargar credenciales desde variables de entorno
   ```java
   public class SmtpEmailProvider implements EmailProvider {
       private final String apiKey = System.getenv("SMTP_API_KEY");
       // ...
   }
   ```

2. **Vault o Secret Manager**: Para produccion, usar servicios como AWS Secrets Manager, HashiCorp Vault, o Azure Key Vault

3. **Nunca** almacenar credenciales en:
   - Codigo fuente
   - `pom.xml` o `build.gradle`
   - Archivos de configuracion commiteados al repositorio
   - Dockerfiles

4. Agregar al `.gitignore` archivos que puedan contener credenciales:
   ```
   .env
   credentials.json
   *.key
   *.pem
   ```

## Arquitectura y Decisiones de Diseno

### Patrones de Diseno Aplicados

| Patron | Donde | Por que |
|--------|-------|---------|
| **Strategy** | `NotificationSender` + implementaciones | Cada canal tiene su propio algoritmo de validacion y envio, intercambiables en runtime |
| **Template Method** | `AbstractNotificationSender<T>` | Elimina duplicacion del flujo cast → validate → send → error wrapping en los 4 senders |
| **Builder** | `Notification.Builder<T>` con herencia | Construccion fluida de objetos inmutables con campos opcionales. El self-type recursivo permite que builders hijos hereden metodos del padre |
| **Registry** | `ChannelRegistry` | Desacopla la resolucion de senders del servicio. Permite registro dinamico sin enums |
| **Facade** | `NotificationService` | Punto de entrada unico que oculta la complejidad del registry, resolucion y manejo de errores parciales |
| **SPI/ServiceLoader** | `ChannelRegistry.discoverSenders()` | Permite auto-descubrimiento de canales de terceros sin acoplamiento en tiempo de compilacion |

### Principios SOLID

- **SRP**: Cada clase tiene una sola razon de cambio (modelo, validacion, envio, registro, orquestacion)
- **OCP**: Agregar un canal nuevo no requiere modificar ninguna clase existente
- **LSP**: Todos los senders son sustituibles a traves de la interfaz `NotificationSender`. **Nota**: cada sender valida el tipo concreto de `Notification` que recibe (ej: `EmailSender` rechaza `SmsNotification`). Esto es una limitacion inherente al diseno tipado — el contrato de `send(Notification)` acepta el tipo base, pero cada canal necesita campos especificos. El trade-off es intencional: se prioriza type-safety en tiempo de ejecucion sobre sustituibilidad total, ya que el `ChannelRegistry` garantiza que cada canal recibe su tipo correcto
- **ISP**: Cada canal tiene su propia interfaz Provider con solo los metodos que necesita
- **DIP**: Los senders dependen de interfaces Provider, no de implementaciones concretas. No hay dependencia a infraestructura

## Testing

```bash
mvn test
```

76 tests organizados en piramide:

- **Unit tests** (66): Builders, senders, service, registry — con Mockito para providers
- **Contract tests** (7): Flujos completos como los usaria un consumidor, sin mocks — providers lambda
- **Concurrency tests** (3): Registro concurrente con multiples threads, lectura simultanea durante escritura, y descubrimiento SPI

No hay dependencias de red ni servicios externos. No se usa `Thread.sleep`.

### Thread Safety

| Componente | Thread-safe | Mecanismo |
|------------|:-----------:|-----------|
| Modelos (`*Notification`, `NotificationResult`) | Si | Inmutables, campos `final`, copias defensivas |
| Senders | Si* | Campos `final`, sin estado mutable. *Depende de que el Provider sea thread-safe |
| `ChannelRegistry` | Si | `ConcurrentHashMap`, `Map.copyOf()` para snapshots |
| `NotificationService` | Si | Campo `final`, variables locales en `sendAll()` |

## Versionado

Esta libreria sigue [Semantic Versioning 2.0.0](https://semver.org/):

- **MAJOR** (X.0.0): Cambios que rompen compatibilidad (remover metodos publicos, cambiar firmas, cambiar comportamiento de excepciones)
- **MINOR** (0.X.0): Nuevas funcionalidades compatibles (nuevo canal, nuevo metodo en interfaces existentes con default)
- **PATCH** (0.0.X): Bug fixes que no cambian la API publica

**Garantia**: Dentro de una misma version MAJOR, las actualizaciones MINOR y PATCH son drop-in replacements. Cualquier clase o metodo que se deprece se marcara con `@Deprecated(forRemoval = true, since = "x.y")` y se mantendra al menos una version MINOR antes de su eliminacion.

## Uso de IA

Se utilizo **Claude** como herramienta de asistencia durante el desarrollo para:
- Validar decisiones de diseno (patrones, jerarquia de excepciones)
- Revisar cumplimiento de principios SOLID
- Identificar codigo muerto y oportunidades de mejora
- Generar la estructura base de tests

Todas las decisiones de arquitectura (Strategy sobre if-else, Template Method para eliminar duplicacion, interfaces Provider segregadas por canal, registry sin singleton) fueron decisiones propias basadas en los requerimientos del reto. La IA se uso como herramienta de revision y aceleracion, no como generador de decisiones.

## Requisitos

- Java 17+
- Maven 3.8+

## Licencia

**Proprietary Software** - Copyright (c) 2026 Edgar Miguel Mamani Condori. Todos los derechos reservados.

Este software es propiedad exclusiva del autor. Queda estrictamente prohibido su uso, copia, modificacion o distribucion sin autorizacion previa por escrito.

Para consultas sobre licenciamiento comercial: **miguel.coder.pe@gmail.com**

Ver [LICENSE](LICENSE) para los terminos completos.
