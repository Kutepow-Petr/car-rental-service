set BACKUP_DIR="S:\New folder\car-rental-service\db\backups\%DATE%.dump"
pg_dump -U postgres -F c -f %BACKUP_DIR% car_rental
pause