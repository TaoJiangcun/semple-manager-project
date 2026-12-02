FROM java:8
MAINTAINER  leven
ADD . /usr/local/service/semple-manager-base/
WORKDIR /usr/local/service/semple-manager-base/
VOLUME ["/usr/local/service/logs/semple-manager-base/"]
RUN \
    echo "Asia/Shanghai" > /etc/timezone && \
    chmod +x /usr/local/service/semple-manager-base/semple-manager-base.sh
#CMD ["/usr/local/service/semple-manager-base/semple-manager-base.sh"]
ENTRYPOINT ["java","-Xms512m","-Xmx512m","-XX:+HeapDumpOnOutOfMemoryError","-XX:HeapDumpPath=/usr/local/service/logs/semple-manager-base/heap.hprof","-jar","/usr/local/service/semple-manager-base/semple-manager-base.jar"]