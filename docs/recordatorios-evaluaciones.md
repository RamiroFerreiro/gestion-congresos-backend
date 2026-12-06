# Recordatorios de publicación de evaluaciones

La fecha planificada se interpreta en America/Argentina/Buenos_Aires y es informativa. La publicación se realiza manualmente mediante el endpoint existente. El proceso está habilitado por defecto; `EVALUATION_REMINDER_ENABLED=false` lo deshabilita. El sondeo se configura con `EVALUATION_REMINDER_POLL_MS` (60 segundos por defecto); SMTP usa los límites configurables `MAIL_CONNECTION_TIMEOUT_MS`, `MAIL_TIMEOUT_MS` y `MAIL_WRITE_TIMEOUT_MS` (10 segundos por defecto). Los reintentos esperan 1, 2, 4, 8, 16, 32 y luego 60 minutos.

Para bases existentes, aplicar [el script de migración](evaluation-reminders-mysql.sql) antes de arrancar esta versión. Hibernate `ddl-auto=update` no sustituye una migración controlada ni un respaldo. Los congresos BATCH preexistentes obtienen un registro de programación cuando el proceso detecta su fecha vencida.

El bloqueo de la fila del congreso serializa cada envío con la edición y la publicación manual. El resultado por destinatario se guarda en una transacción independiente. Si SMTP acepta el mensaje y el proceso se interrumpe antes de confirmar la transacción, se puede enviar nuevamente: la aceptación SMTP tampoco garantiza entrega al buzón.
