#!/usr/bin/env bash
# Instance locale persistante, indépendante du service MySQL de l'application.
set -euo pipefail
umask 077
cd "$(dirname "$0")/.."
dir="$PWD/database/.demo"
port=33317
socket="$dir/mysql.sock"
admin=(mysqladmin --defaults-file="$dir/admin.cnf" --protocol=socket --socket="$socket")

preparer() {
    mkdir -p "$dir"
    if [[ -f "$dir/db.properties" && -f "$dir/admin.cnf" ]]; then
        return
    fi
    if [[ -e "$dir/data" || -e "$dir/admin.cnf" || -e "$dir/db.properties" ]]; then
        echo "Installation de démonstration incomplète. Aucune donnée écrasée." >&2
        exit 1
    fi

    local secret compte
    secret=$(openssl rand -hex 32)
    compte=$(openssl rand -hex 32)
    mysqld --no-defaults --datadir="$dir/data" --initialize-insecure --log-error="$dir/mysql.log"
    # Le premier démarrage définit les secrets avant d'accepter des connexions.
    cat > "$dir/init.sql" <<SQL
ALTER USER 'root'@'localhost' IDENTIFIED BY '$secret';
CREATE DATABASE IF NOT EXISTS registre_demo_db CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'demo_local'@'127.0.0.1' IDENTIFIED BY '$compte';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, REFERENCES ON registre_demo_db.* TO 'demo_local'@'127.0.0.1';
SQL
    printf '[client]\nuser=root\npassword=%s\n' "$secret" > "$dir/admin.cnf"
    printf 'db.url=jdbc:mysql://127.0.0.1:%s/registre_demo_db\ndb.username=demo_local\ndb.password=%s\n' \
        "$port" "$compte" > "$dir/db.properties"
}

demarrer() {
    preparer
    if "${admin[@]}" ping --silent >/dev/null 2>&1; then
        return
    fi
    local options=(--mysqlx=OFF)
    if [[ -f "$dir/init.sql" ]]; then
        options+=("--init-file=$dir/init.sql")
    fi
    mysqld --no-defaults --daemonize --datadir="$dir/data" --socket="$socket" \
        --pid-file="$dir/mysql.pid" --log-error="$dir/mysql.log" \
        --bind-address=127.0.0.1 --port="$port" --secure-file-priv=NULL \
        --local-infile=OFF --skip-name-resolve "${options[@]}"
    "${admin[@]}" ping --silent >/dev/null
    if [[ -f "$dir/init.sql" ]]; then
        rm "$dir/init.sql"
    fi
    echo "Instance de démonstration disponible sur le port $port."
}

case "${1:-}" in
    start) demarrer ;;
    init|verify)
        demarrer
        mvn -q compile
        pilote="$HOME/.m2/repository/com/mysql/mysql-connector-j/9.2.0/mysql-connector-j-9.2.0.jar"
        if [[ "$1" == verify ]]; then
            exec java -cp "target/classes:$pilote" com.registre.utils.DemoDataInitializer --verify
        fi
        exec java -cp "target/classes:$pilote" com.registre.utils.DemoDataInitializer
        ;;
    run)
        demarrer
        exec mvn -Pdemo javafx:run
        ;;
    stop)
        if [[ -f "$dir/admin.cnf" && -S "$socket" ]]; then
            "${admin[@]}" shutdown
        fi
        ;;
    *) echo "Usage : bash scripts/demo.sh {start|init|verify|run|stop}" >&2; exit 1 ;;
esac
