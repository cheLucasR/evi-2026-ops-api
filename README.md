  
  
# evi-2026-ops-api — API de Gestión de Novedades Operativas

Servicio backend desarrollado en **Java 17** y **Spring Boot 4.2.0** con persistencia en **MySQL 8**, completamente containerizado y orquestado mediante **Docker** y **Docker Compose**. Permite registrar, consultar y gestionar novedades operativas en un entorno portátil, reproducible y desacoplado de la configuración local.



## 1. Arquitectura de la Solución

La solución se despliega mediante dos contenedores aislados dentro de una red interna de Docker (`bridge`), garantizando que la API espere a que el motor de base de datos esté saludable antes de iniciar.


flowchart LR
    Cliente[Cliente HTTP / curl / Postman] -->|HTTP :8083| API[Contenedor API<br/>Spring Boot 4.2.0 / Java 17<br/>Puerto interno: 8083]
    API -->|JDBC :3306<br/>Red interna Docker| DB[(Contenedor MySQL 8<br/>Base: novedades)]
    DB --- VOL[(Volumen Persistente<br/>Docker Named Volume)]
    
    
Componentes del sistema
Servicio API (novedades-api): Compilado mediante multi-stage build (Maven + Eclipse Temurin JRE 17 sobre usuario no-root) y expuesto en el puerto 8083.

Servicio de base de datos (ops-db): Instancia de MySQL 8 con healthcheck (mysqladmin ping) y almacenamiento persistente en volumen nombrado (ops_mysql_data).

Variables de entorno: Inyectadas desde .env (excluido del repositorio mediante .gitignore) a partir de la plantilla .env.example.

2. Requisitos Previos
Git

Docker Desktop (o Docker Engine con soporte para docker compose)

Puerto 8083 disponible en el equipo (y el puerto configurado para MySQL, por ejemplo 3307 en el host si se publica).
## Crear el archivo .env a partir de .env.example:
En Windows (CMD):
copy .env.example .env

##  Construir imágenes y levantar los servicios:
docker compose up -d --build

## Verificar el estado de los contenedores y logs:

docker compose ps
docker compose logs -f

##Prueba Funcional de Endpoints
Registrar una novedad operativa (POST):

curl -X POST http://localhost:8083/api/novedades \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Control de turno",
    "descripcion": "Verificacion inicial de equipos y registro de novedad operativa",
    "estado": "ABIERTA"
  }'

##Consultar novedades registradas (GET):
curl -X GET http://localhost:8083/api/novedades

##Persistencia de datos (down -> up)
###Se cargaron registros de prueba mediante POST en http://localhost:8083/api/novedades.
###Se detuvieron y eliminaron los contenedores manteniendo los volúmenes:
docker compose down

###Se levantó nuevamente el entorno:
docker compose up -d

###Se consultó GET http://localhost:8083/api/novedades, confirmando que los registros se mantuvieron intactos gracias al volumen ops_mysql_data.

##5.3. Respaldo y recuperación ante pérdida de datos
###Generar respaldo lógico en .sql:

###docker exec ops-db mysqldump -u root -p"$MYSQL_ROOT_PASSWORD" novedades > backup_novedades.sql
###Simular pérdida total eliminando contenedores y volúmenes (-v) y levantar limpio:
docker compose down -v
docker compose up -d

###Restaurar el respaldo en la base nueva:
###En Windows (CMD):
type backup_novedades.sql | docker exec -i ops-db mysql -u root -p<PASSWORD_ROOT> novedades


###Análisis de recuperación:
Tiempo estimado de recuperación (RTO): Menos de 1 minuto desde el arranque del servicio limpio hasta la importación del archivo .sql y verificación en la API.

Datos en riesgo ante falla (RPO): Las operaciones de escritura (POST, PUT, DELETE) realizadas entre el último mysqldump y la ocurrencia del incidente.

##. Prueba de Portabilidad (Clonado en Entorno Limpio)
Realicé el trabajo de forma individual y validé el despliegue en un directorio/entorno limpio clonando directamente desde https://github.com/cheLucasR/evi-2026-ops-api.git, copiando .env.example a .env y ejecutando docker compose up -d --build siguiendo únicamente las instrucciones de este README.md, verificando que la aplicación levantó y respondió sin pasos manuales adicionales.

##. Bitácora de Decisiones Técnicas
###Decisión 1: Espera de base de datos con healthcheck y depends_on (service_healthy)
Qué esperaba: Que al declarar depends_on en compose.yaml, el contenedor de Spring Boot aguardara hasta que MySQL estuviera listo para aceptar conexiones JDBC.

Qué observé: El contenedor de base de datos entra en estado running antes de completar su inicialización interna, lo que puede generar reintentos o fallos iniciales de conexión si la API arranca demasiado rápido.

Conclusión: Configuré healthcheck con mysqladmin ping en ops-db y condition: service_healthy en depends_on de novedades-api para ordenar el arranque de forma confiable.

###Decisión 2: Separación entre .env.example y .env ignorado por Git
Qué esperaba: Poder correr el proyecto en desarrollo local y en Docker Compose sin exponer credenciales reales en el repositorio ni tener que modificar application.properties en cada ejecución.

Qué observé: Mantener datos de conexión fijos o archivos de entorno con valores sensibles en el repositorio compromete la seguridad y dificulta la portabilidad en otros equipos.

Conclusión: Utilicé placeholders con valores por defecto en application.properties, agregué .env a .gitignore y dejé versionada la plantilla .env.example con valores ficticios.

##Autoevaluación según Rúbrica
###Criterio	    /   Nivel alcanzado	 /  Justificación
Dockerfile	    /  Destacado         /  Build en etapas (Maven + JRE 17), ejecución con usuario no-root                                             .                                       y configuración por variables de entorno

Docker Compose   /  Destacado        /  Servicios de API y base de datos en red dedicada, healthcheck con (compose.yaml)                          service_healthy y volumen persistente.

Secretos y       /  Destacado        /  .env ignorado en Git, .env.example con valores de ejemplo y sin        configuracion                           credenciales reales en el código.

Persistencia y   /  Destacado        /   Pruebas de down/up con volumen y respaldo/restauración con                    recuperacion                             mysqldump incluyendo análisis de RTO y RPO.

Documentación y  /  Destacado        /   README.md reproducible paso a paso, diagrama de arquitectura,      portabilidad                             bitácora de 2 decisiones y prueba de clonado limpio.     




