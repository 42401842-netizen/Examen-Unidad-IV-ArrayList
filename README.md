# Banca en Línea — JavaFX con Scene Builder
## Proyecto: POO II — Interfaces Gráficas con JavaFX
### Universidad Autónoma de Zacatecas, Campus Jalpa

---

## Estructura del proyecto

```
BancaEnLinea/
└── src/
    └── bancaenlinea/
        ├── Main.java                         ← Punto de entrada
        ├── modelo/
        │   └── Cuenta.java                   ← Clase de datos + lógica
        ├── controlador/
        │   ├── LoginController.java
        │   ├── PrincipalController.java
        │   └── CuentaController.java
        ├── vista/
        │   ├── Login.fxml
        │   ├── Principal.fxml
        │   └── MiCuenta.fxml
        └── resources/
            ├── estilos.css
            └── fotos/
                ├── admin.png     ← Agrega tu foto aquí
                ├── juan.png
                ├── maria.png
                └── default.png  ← Imagen por defecto si no existe la foto
```

---

## Cómo importar en Apache NetBeans

1. Abre NetBeans → **File → New Project**
2. Selecciona **Java with Ant → JavaFX Application**
3. Ponle nombre: `BancaEnLinea`
4. Copia los archivos en las rutas indicadas
5. Asegúrate de tener **JavaFX configurado** en el proyecto:
   - Click derecho en el proyecto → **Properties**
   - En **Libraries** agrega el módulo de JavaFX
   - En **Run** → VM Options: `--module-path /ruta/a/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml`

---

## Usuarios de prueba

| Usuario | Contraseña | Saldo inicial |
|---------|-----------|---------------|
| admin   | admin123  | $10,000.00    |
| juan    | juan123   | $25,000.00    |
| maria   | maria123  | $15,500.00    |

---

## Fotos de los clientes

- Las fotos van en `src/bancaenlinea/resources/fotos/`
- Deben ser archivos `.png` de preferencia cuadrados (ej. 200x200 px)
- Si no existe la foto, la aplicación **no falla** (manejo de excepciones implementado)
- Puedes usar cualquier imagen y renombrarla como `admin.png`, `juan.png`, `maria.png`

---

## Funcionalidades implementadas

### ✅ Login
- Validación de campo usuario vacío
- Validación de campo contraseña vacío
- Validación de usuario incorrecto
- Validación de contraseña incorrecta
- Mensaje de error visible

### ✅ Ventana Principal (maximizada)
- Muestra saldo disponible del usuario autenticado
- Botón **Depositar**: abre panel inferior, valida cantidad, actualiza saldo
- Botón **Retirar**: abre panel inferior, valida cantidad, actualiza saldo
- Botón **Mi Cuenta**: abre ventana modal con datos del cliente
- Botón **Salir**: cierra la aplicación
- El panel se oculta al confirmar o cancelar

### ✅ Mi Cuenta (modal)
- Muestra foto del cliente
- Muestra nombre, número de cuenta, teléfono y email
- Se abre como ventana modal (bloquea la principal)

---

## Notas de programación

- La lista de cuentas se maneja con **arreglo `Cuenta[]`** (no ArrayList)
- Los controladores están **separados** por funcionalidad
- Las excepciones de imagen se manejan con try-catch (no cierra inesperadamente)
- El CSS externo `estilos.css` da estilo a botones, títulos, campos, errores y fondos
