#!/usr/bin/env bash
set -euo pipefail

stage=${1:?Missing staging directory}
checksum=${2:?Missing archive checksum}
service=/usr/local/service/semple-manager-out
java=/usr/local/jdk21/bin/java
jar=semple-manager-out.jar
pid_file=semple-manager-out.pid
log=/usr/local/service/logs/semple-manager-out/semple-manager-out.log

fail() {
    echo "$*" >&2
    exit 1
}

service_pid() {
    [[ $1 =~ ^[1-9][0-9]*$ ]] &&
        [[ $(readlink -f "/proc/$1/cwd") == "$service" ]] &&
        [[ $(readlink -f "/proc/$1/exe") == "$java" ]] &&
        grep -Fzqx -- "$jar" "/proc/$1/cmdline"
}

listening() {
    ss -H -ltnp 'sport = :8002' | grep -F "pid=$1," >/dev/null
}

stop_service() {
    local pid=$1 attempt
    [[ $pid =~ ^[1-9][0-9]*$ ]] || return 1
    [[ -e /proc/$pid ]] || return 0
    service_pid "$pid" && kill -TERM "$pid" || return 1
    for ((attempt=0; attempt<45; attempt++)); do
        [[ -e /proc/$pid ]] || return 0
        sleep 1
    done
    [[ ! -e /proc/$pid ]]
}

start_service() {
    local pid attempt
    bash ./semple-manager-out.sh start 9>&- || return 1
    [[ -s $pid_file ]] || return 1
    pid=$(<"$pid_file")
    [[ $pid =~ ^[1-9][0-9]*$ ]] || return 1
    for ((attempt=0; attempt<60; attempt++)); do
        kill -0 "$pid" 2>/dev/null || return 1
        if service_pid "$pid" && listening "$pid"; then
            echo "semple-manager-out PID $pid is listening on 8002."
            return 0
        fi
        sleep 1
    done
    return 1
}

restore_old_release() {
    local pid
    if [[ -s $pid_file ]]; then
        pid=$(<"$pid_file")
        if [[ $pid != "$old" ]]; then
            stop_service "$pid" || return 1
        fi
    fi

    # A backup entry exists only after its live counterpart was moved.
    if [[ -d $backup/lib ]]; then
        if [[ -e lib ]]; then mv -T -- lib "$work/failed-lib" || return 1; fi
        mv -T -- "$backup/lib" lib || return 1
    fi
    if [[ -f $backup/$jar ]]; then
        if [[ -e $jar ]]; then mv -T -- "$jar" "$work/failed-$jar" || return 1; fi
        mv -T -- "$backup/$jar" "$jar" || return 1
    fi
    start_service
}

rollback_on_error() {
    local status=$?
    trap - EXIT
    if ((status != 0)); then
        echo "Deployment failed. Startup log: $log" >&2
        if restore_old_release; then
            echo 'Previous release restored and listening on 8002.' >&2
        else
            echo "Automatic rollback failed. Check the process and files in $work." >&2
        fi
    fi
    exit "$status"
}

[[ $stage =~ ^/tmp/semple-manager\.[A-Za-z0-9]{6}$ ]] || fail "Invalid staging directory: $stage"
[[ $checksum =~ ^[a-f0-9]{64}$ ]] || fail 'Invalid archive checksum.'
ip -4 -o addr show | awk '{print $4}' | grep -E '^10\.1\.3\.33/' >/dev/null ||
    fail 'This script is for the test server 10.1.3.33.'
archive=$stage/semple-manager-out.tar.gz
printf '%s  %s\n' "$checksum" "$archive" | sha256sum -c -

cd "$service"
exec 9>.release.lock
flock -n 9 || fail 'Another semple-manager-out release is in progress.'
[[ -s $jar && -d lib && -s $pid_file && -f semple-manager-out.sh ]] ||
    fail 'The existing JAR, lib directory, PID file or startup script is missing.'
grep -Fxq 'export JAVA_HOME=/usr/local/jdk21' semple-manager-out.sh &&
    bash -n semple-manager-out.sh || fail 'The startup script does not match the JDK 21 setup.'
old=$(<"$pid_file")
service_pid "$old" && listening "$old" || fail "PID $old does not match the running service."

work=$(mktemp -d "$service/.release.XXXXXX")
backup=$work/backup
mkdir "$backup" "$work/incoming"
tar -xzf "$archive" -C "$work/incoming"
[[ -s $work/incoming/$jar && -d $work/incoming/lib ]] || fail 'The archive must contain the JAR and lib directory.'

echo "Rollback directory: $backup"
stop_service "$old" || fail "PID $old did not stop. The existing JAR and lib are still in place."
trap rollback_on_error EXIT
trap 'exit 130' INT
trap 'exit 143' TERM HUP
mv -T -- "$jar" "$backup/$jar"
mv -T -- lib "$backup/lib"
mv -T -- "$work/incoming/$jar" "$jar"
mv -T -- "$work/incoming/lib" lib
start_service || fail 'The new release did not listen on 8002.'
trap - EXIT INT TERM HUP

if ! rm -- "$archive" "$stage/release-out.sh" || ! rmdir -- "$stage" "$work/incoming"; then
    echo "Release is running. Check temporary files in $stage and $work/incoming." >&2
fi
echo "Release is listening. Verify the affected business flow under /out. Rollback directory: $backup"
