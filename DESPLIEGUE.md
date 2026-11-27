# Despliegue en AWS EC2 (Docker)

Una sola instancia EC2 corre los tres servicios con Docker Compose:

| Servicio | Puerto público | URL |
| --- | --- | --- |
| Frontend (React servido por nginx) | 80 | `http://IP_PUBLICA` |
| Backend (Spring Boot) | 8080 | `http://IP_PUBLICA:8080/swagger-ui.html` |
| MySQL 8 | ninguno (solo interno) | — |

Los datos de MySQL quedan en un volumen de Docker: sobreviven a reinicios y a nuevas versiones.

## 1. Crear la instancia

1. En la consola de AWS entra a **EC2 → Launch instance**.
2. Nombre: `hikeshop`. Imagen: **Ubuntu Server 24.04 LTS**.
3. Tipo: **t3.small** o **t2.medium** (con 1 GB de RAM la compilación se queda sin memoria).
4. Par de llaves: crea uno o usa el de tu laboratorio.
5. En **Network settings → Edit**, agrega reglas de entrada (*Inbound rules*):
   - SSH, puerto 22 (ya viene).
   - HTTP, puerto 80, origen `0.0.0.0/0`.
   - Custom TCP, puerto 8080, origen `0.0.0.0/0`.
6. Almacenamiento: 20 GB. **Launch instance**.
7. Copia la **Public IPv4 address** de la instancia (ejemplo: `54.210.10.20`).

## 2. Instalar Docker y Git

Conéctate con **Connect → EC2 Instance Connect** (se abre una terminal en el navegador) y ejecuta:

```bash
sudo apt update && sudo apt install -y docker.io docker-compose-v2 git
```

## 3. Descargar los dos repositorios (uno al lado del otro)

```bash
git clone https://github.com/pipemallada/HikeProShop.git
git clone https://github.com/pipemallada/HikeProShopBackend.git
cd HikeProShopBackend
```

## 4. Configurar las variables (archivo .env)

```bash
cp .env.example .env
openssl rand -base64 48     # copia el resultado: será tu JWT_SECRET
nano .env
```

Completa el archivo con tu IP pública (sin espacios):

```
DB_PASSWORD=una-clave-segura-para-mysql
JWT_SECRET=el-texto-que-genero-openssl
FRONTEND_URL=http://54.210.10.20
BACKEND_URL=http://54.210.10.20:8080
```

Guarda con `Ctrl+O`, `Enter` y sal con `Ctrl+X`. El `.env` queda solo en el servidor, nunca en GitHub.

## 5. Levantar todo

```bash
sudo docker compose up -d --build
```

La primera vez tarda unos minutos (descarga imágenes y compila backend y frontend). Revisa que estén arriba:

```bash
sudo docker compose ps                 # los 3 servicios deben decir "running" / "healthy"
sudo docker compose logs -f backend    # Ctrl+C para salir de los logs
```

Prueba en el navegador:

- Tienda: `http://54.210.10.20`
- Swagger: `http://54.210.10.20:8080/swagger-ui.html`

## Comandos útiles

| Para | Comando (dentro de `HikeProShopBackend`) |
| --- | --- |
| Subir una nueva versión | `git pull && (cd ../HikeProShop && git pull) && sudo docker compose up -d --build` |
| Detener todo | `sudo docker compose down` (los datos se mantienen) |
| Respaldar la base | `sudo docker compose exec mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" hikeshop' > respaldo.sql` |
| Ver las tablas | `sudo docker compose exec mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" hikeshop -e "show tables"'` |

## Si la IP pública cambia

En AWS Academy la IP cambia cada vez que se reinicia el laboratorio (salvo que uses una *Elastic IP*).
Actualiza `FRONTEND_URL` y `BACKEND_URL` en el `.env` y vuelve a ejecutar `sudo docker compose up -d --build`:
el frontend se reconstruye con la nueva URL de la API y el backend actualiza CORS.

## Problemas comunes

- **La página no carga:** revisa las reglas de entrada del *security group* (puertos 80 y 8080).
- **"No se pudo conectar con el servidor" en la tienda:** `BACKEND_URL` no coincide con la IP actual.
- **Error de CORS en la consola del navegador:** `FRONTEND_URL` debe ser exactamente la URL que abres (con `http://` y sin `/` al final).
- **El build se detiene sin error:** la instancia tiene poca RAM; usa t3.small o superior.
