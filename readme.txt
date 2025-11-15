*Confifuración para ejecutar sendmail*

Archivo de configuración: application.properties
org.buroempresas.sender -> Correo del remitente
org.buroempresas.password -> Contraseña del correo del remitente
org.buroempresas.recipient -> Correo/s del destinatario (puede agregar 1 o mas correos separados por una coma (,))
org.buroempresas.recipient.cc -> Correo/s de destinatario con copia (puede agregar 1 o mas correos separados por una coma (,))
org.buroempresas.recipient.bcc -> Correo/s de destinatario con copia oculta (puede agregar 1 o mas correos separados por una coma (,))
org.buroempresas.subject -> Asunto del email
org.buroempresas.messageFilePath -> Nombre del archivo que contendrá el mensaje del correo (el archivo debe de ir adentro de la carpeta send-mail y debe de ser un .txt que es con el que probe que funcionara)
org.buroempresas.attachedFilePath -> Nombre del archivo que se adjuntara en el correo (el archivo debe de ir adentro de la carpeta send-mail)
org.buroempresas.supplierOption -> Tipo de correo que se enviara, debe de poner el número de opción que se desea: 1.-Gmail, 2.-Outlook/Hotmail, 3.-Personalizado
* Información extra del email personalizado (si se elige la opción 3) en este caso buro empresas *
org.buroempresas.host -> Host del correo de la empresa
org.buroempresas.port -> Puerto que utiliza el correo de la empresa
org.buroempresas.useSSL -> ¿Usa SSL? Poner true o false