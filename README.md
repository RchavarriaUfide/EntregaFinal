# Fidness - Entrega Final
Aplicación de escritorio en Java para consultar ejercicios del gimnasio Fidness.
## Cómo ejecutar
1.	Abrir el archivo de base de datos en mysql y cargar la tabla.
2.	Configurar el usuario y contraseña de mysql en BaseDatos.java para que el servidor pueda conectarse.
3.	Abrir el proyecto en NetBeans
4.	Ejecutar con Run la clase VentanaServidor
5.	Ejecutar con Run la clase Main
## Usuarios precargados
| Usuario | Contraseña |
|---------|------------|
| Romario | 1234       |
| Ana     | abcd       |
| Carlos  | 1111       |
El usuario y la contraseña distinguen entre mayúsculas y minúsculas.
## Cómo usar la aplicación
1. Iniciar sesión: ingresar usuario y contraseña y presionar "Iniciar Sesion". Si hay campos vacíos o los datos son incorrectos, se muestra un mensaje de error.
2. Filtrar el catálogo: en el combo "Tipo" elegir Todos, Pierna, Espalda o Brazo. La lista se actualiza al seleccionar.
3. Ver un ejercicio: hacer clic sobre un ejercicio para abrir su detalle (tipo, músculos, video e instrucciones). Con "Regresar al catálogo" se vuelve a la lista.
4. Cerrar sesión: presionar "Salir" en la barra inferior para volver al inicio de sesión.
