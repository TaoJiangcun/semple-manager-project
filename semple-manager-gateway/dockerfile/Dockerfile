FROM java:8
MAINTAINER  leven
ADD . /usr/local/service/semple-manager-gateway/
WORKDIR /usr/local/service/semple-manager-gateway/
VOLUME ["/usr/local/service/logs/semple-manager-gateway/"]
RUN \
    echo "Asia/Shanghai" > /etc/timezone && \
    chmod +x /usr/local/service/semple-manager-gateway/semple-manager-gateway.sh
#CMD ["/usr/local/service/semple-manager-base/semple-manager-base.sh"]
ENTRYPOINT ["java","-Xms256m","-Xmx256m","-XX:+HeapDumpOnOutOfMemoryError","-XX:HeapDumpPath=/usr/local/service/logs/semple-manager-gateway/heap.hprof","-jar","/usr/local/service/semple-manager-gateway/semple-manager-gateway.jar"]