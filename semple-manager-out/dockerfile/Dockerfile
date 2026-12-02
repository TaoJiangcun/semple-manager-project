FROM java:8
MAINTAINER  leven
ADD . /usr/local/service/semple-manager-out/
WORKDIR /usr/local/service/semple-manager-out/
VOLUME ["/usr/local/service/logs/semple-manager-out/"]
RUN \
    echo "Asia/Shanghai" > /etc/timezone && \
    chmod +x /usr/local/service/semple-manager-out/semple-manager-out.sh
#CMD ["/usr/local/service/semple-manager-base/semple-manager-base.sh"]
ENTRYPOINT ["java","-Xms512m","-Xmx512m","-XX:+HeapDumpOnOutOfMemoryError","-XX:HeapDumpPath=/usr/local/service/logs/semple-manager-out/heap.hprof","-jar","/usr/local/service/semple-manager-out/semple-manager-out.jar"]